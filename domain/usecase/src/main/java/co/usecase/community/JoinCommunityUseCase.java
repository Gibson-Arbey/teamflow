package co.usecase.community;

import co.model.community.Community;
import co.model.community.CommunityVisibility;
import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.model.membership.CommunityRole;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.usecase.community.exception.CommunityAccessDeniedException;
import co.usecase.community.exception.CommunityNotFoundException;
import co.usecase.community.exception.MembershipConflictException;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class JoinCommunityUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Membership execute(UUID userId, UUID communityId) {
        if (userId == null || communityId == null) {
            throw new InvalidFieldException("User and community ids are required");
        }

        Community community = communityRepository.findById(communityId);
        if (community == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership current = membershipRepository.findByUserIdAndCommunityId(userId, communityId);
        validateExistingMembership(current);

        MembershipStatus requestedStatus = community.getVisibility() == CommunityVisibility.PUBLIC
                ? MembershipStatus.ACTIVE
                : MembershipStatus.PENDING;

        Membership membership = current == null
                ? Membership.create(userId, communityId, CommunityRole.MEMBER, requestedStatus)
                : Membership.restore(
                        current.getId(),
                        userId,
                        communityId,
                        CommunityRole.MEMBER,
                        requestedStatus,
                        LocalDateTime.now()
                );

        return membershipRepository.save(membership);
    }

    private void validateExistingMembership(Membership membership) {
        if (membership == null || membership.getStatus() == MembershipStatus.LEFT
                || membership.getStatus() == MembershipStatus.REJECTED) {
            return;
        }
        if (membership.getStatus() == MembershipStatus.SUSPENDED) {
            throw new CommunityAccessDeniedException("Suspended members cannot rejoin this community");
        }
        if (membership.getStatus() == MembershipStatus.PENDING) {
            throw new MembershipConflictException("A request to join this community is already pending");
        }
        throw new MembershipConflictException("User is already an active member of this community");
    }
}
