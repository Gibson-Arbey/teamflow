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

import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class ReviewMembershipRequestUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Membership approve(UUID actorId, UUID communityId, UUID requesterId) {
        return review(actorId, communityId, requesterId, MembershipStatus.ACTIVE);
    }

    public Membership reject(UUID actorId, UUID communityId, UUID requesterId) {
        return review(actorId, communityId, requesterId, MembershipStatus.REJECTED);
    }

    private Membership review(UUID actorId, UUID communityId, UUID requesterId, MembershipStatus result) {
        if (actorId == null || communityId == null || requesterId == null) {
            throw new InvalidFieldException("Actor, community and requester ids are required");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership reviewer = membershipRepository.findByUserIdAndCommunityId(actorId, communityId);
        if (reviewer == null || reviewer.getStatus() != MembershipStatus.ACTIVE
                || !reviewer.getRole().canReviewMembershipRequests()) {
            throw new CommunityAccessDeniedException(
                    "Only active community owners or admins can review membership requests"
            );
        }

        Membership request = membershipRepository.findByUserIdAndCommunityId(requesterId, communityId);
        if (request == null) {
            throw new MembershipNotFoundException(requesterId, communityId);
        }
        if (request.getStatus() != MembershipStatus.PENDING) {
            throw new MembershipConflictException("Membership is not awaiting review");
        }

        Membership reviewed = Membership.restore(
                request.getId(),
                request.getUserId(),
                request.getCommunityId(),
                request.getRole(),
                result,
                result == MembershipStatus.ACTIVE ? LocalDateTime.now() : request.getJoinedAt()
        );
        return membershipRepository.save(reviewed);
    }
}
