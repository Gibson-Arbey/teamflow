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
public class LeaveCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Membership execute(UUID userId, UUID communityId) {
        if (userId == null || communityId == null) {
            throw new InvalidFieldException("User and community ids are required");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership membership = membershipRepository.findByUserIdAndCommunityId(userId, communityId);
        if (membership == null) {
            throw new MembershipNotFoundException(userId, communityId);
        }
        if (membership.getRole() == CommunityRole.OWNER) {
            throw new CommunityAccessDeniedException("Ownership must be transferred before leaving the community");
        }
        if (membership.getStatus() == MembershipStatus.SUSPENDED) {
            throw new CommunityAccessDeniedException("Suspended members cannot leave to bypass their suspension");
        }
        if (membership.getStatus() != MembershipStatus.ACTIVE
                && membership.getStatus() != MembershipStatus.PENDING) {
            throw new MembershipConflictException("User is not currently a member of this community");
        }

        Membership leftMembership = Membership.restore(
                membership.getId(),
                membership.getUserId(),
                membership.getCommunityId(),
                membership.getRole(),
                MembershipStatus.LEFT,
                membership.getJoinedAt()
        );
        return membershipRepository.save(leftMembership);
    }
}
