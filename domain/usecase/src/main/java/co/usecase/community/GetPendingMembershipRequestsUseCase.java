package co.usecase.community;

import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.usecase.community.exception.CommunityAccessDeniedException;
import co.usecase.community.exception.CommunityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class GetPendingMembershipRequestsUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public List<Membership> execute(UUID actorId, UUID communityId) {
        if (actorId == null || communityId == null) {
            throw new InvalidFieldException("Actor and community ids are required");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership requester = membershipRepository.findByUserIdAndCommunityId(actorId, communityId);
        if (requester == null || requester.getStatus() != MembershipStatus.ACTIVE
                || !requester.getRole().canReviewMembershipRequests()) {
            throw new CommunityAccessDeniedException(
                    "Only active community owners or admins can review membership requests"
            );
        }

        return membershipRepository.findByCommunityIdAndStatus(communityId, MembershipStatus.PENDING);
    }
}
