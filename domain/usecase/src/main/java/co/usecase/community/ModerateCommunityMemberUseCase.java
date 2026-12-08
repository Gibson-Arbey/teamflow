package co.usecase.community;

import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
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
public class ModerateCommunityMemberUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Membership execute(
            UUID actorId,
            UUID communityId,
            UUID targetUserId,
            MembershipStatus requestedStatus
    ) {
        if (actorId == null || communityId == null || targetUserId == null || requestedStatus == null) {
            throw new InvalidFieldException("Actor, community, member and status are required");
        }
        if (requestedStatus != MembershipStatus.ACTIVE
                && requestedStatus != MembershipStatus.SUSPENDED
                && requestedStatus != MembershipStatus.LEFT) {
            throw new InvalidFieldException("Member status can only be changed to ACTIVE, SUSPENDED or LEFT");
        }
        if (actorId.equals(targetUserId)) {
            throw new CommunityAccessDeniedException("Members cannot suspend or remove themselves through moderation");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership actorMembership = membershipRepository.findByUserIdAndCommunityId(actorId, communityId);
        Membership targetMembership = membershipRepository.findByUserIdAndCommunityId(targetUserId, communityId);
        requireCanModerate(actorMembership, targetMembership, targetUserId, communityId);

        boolean activeMember = targetMembership.getStatus() == MembershipStatus.ACTIVE;
        boolean suspendedMember = targetMembership.getStatus() == MembershipStatus.SUSPENDED;
        boolean validTransition = activeMember
                && (requestedStatus == MembershipStatus.SUSPENDED || requestedStatus == MembershipStatus.LEFT)
                || suspendedMember
                && (requestedStatus == MembershipStatus.ACTIVE || requestedStatus == MembershipStatus.LEFT);
        if (!validTransition) {
            throw new MembershipConflictException(
                    "Active members can be suspended or removed; suspended members can be reactivated or removed"
            );
        }

        Membership updated = Membership.restore(
                targetMembership.getId(),
                targetMembership.getUserId(),
                targetMembership.getCommunityId(),
                targetMembership.getRole(),
                requestedStatus,
                targetMembership.getJoinedAt()
        );
        return membershipRepository.save(updated);
    }

    private void requireCanModerate(
            Membership actor,
            Membership target,
            UUID targetUserId,
            UUID communityId
    ) {
        if (target == null) {
            throw new MembershipNotFoundException(targetUserId, communityId);
        }
        if (actor == null || actor.getStatus() != MembershipStatus.ACTIVE) {
            throw new CommunityAccessDeniedException("An active membership is required to moderate members");
        }
        if (!actor.getRole().canModerate(target.getRole())) {
            throw new CommunityAccessDeniedException("Your community role cannot moderate this member");
        }
    }
}
