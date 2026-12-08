package co.usecase.community;

import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.model.membership.CommunityRole;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.usecase.community.exception.CommunityAccessDeniedException;
import co.usecase.community.exception.CommunityNotFoundException;
import co.usecase.community.exception.MembershipConflictException;
import co.usecase.community.exception.MembershipNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class AssignCommunityRoleUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Membership execute(
            UUID actorId,
            UUID communityId,
            UUID targetUserId,
            CommunityRole requestedRole
    ) {
        if (actorId == null || communityId == null || targetUserId == null || requestedRole == null) {
            throw new InvalidFieldException("Actor, community, member and role are required");
        }
        if (actorId.equals(targetUserId)) {
            throw new CommunityAccessDeniedException("Members cannot change their own community role");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership actorMembership = membershipRepository.findByUserIdAndCommunityId(actorId, communityId);
        if (actorMembership == null || actorMembership.getStatus() != MembershipStatus.ACTIVE) {
            throw new CommunityAccessDeniedException("An active community membership is required to assign roles");
        }

        Membership targetMembership = membershipRepository.findByUserIdAndCommunityId(targetUserId, communityId);
        if (targetMembership == null) {
            throw new MembershipNotFoundException(targetUserId, communityId);
        }
        if (targetMembership.getStatus() != MembershipStatus.ACTIVE) {
            throw new MembershipConflictException("Roles can only be assigned to active members");
        }
        if (!actorMembership.getRole().canAssignRole(targetMembership.getRole(), requestedRole)) {
            throw new CommunityAccessDeniedException("Your community role cannot assign the requested role");
        }
        if (targetMembership.getRole() == requestedRole) {
            return targetMembership;
        }

        Membership updated = Membership.restore(
                targetMembership.getId(),
                targetMembership.getUserId(),
                targetMembership.getCommunityId(),
                requestedRole,
                targetMembership.getStatus(),
                targetMembership.getJoinedAt()
        );
        return membershipRepository.save(updated);
    }
}
