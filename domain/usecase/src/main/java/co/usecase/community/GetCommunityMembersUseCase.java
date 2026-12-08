package co.usecase.community;

import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.model.user.UserPublicProfile;
import co.model.user.gateways.UserRepository;
import co.usecase.community.exception.CommunityAccessDeniedException;
import co.usecase.community.exception.CommunityNotFoundException;
import co.usecase.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class GetCommunityMembersUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public List<CommunityMemberDetails> execute(UUID actorId, UUID communityId) {
        if (actorId == null || communityId == null) {
            throw new InvalidFieldException("Actor and community ids are required");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership requester = membershipRepository.findByUserIdAndCommunityId(actorId, communityId);
        if (requester == null || requester.getStatus() != MembershipStatus.ACTIVE) {
            throw new CommunityAccessDeniedException("An active community membership is required to list members");
        }

        List<Membership> memberships = membershipRepository.findByCommunityIdAndStatus(
                communityId, MembershipStatus.ACTIVE
        );
        List<UUID> userIds = memberships.stream().map(Membership::getUserId).toList();
        Map<UUID, UserPublicProfile> profilesByUserId = userRepository.findPublicProfilesByIds(userIds).stream()
                .collect(Collectors.toMap(UserPublicProfile::userId, Function.identity()));

        return memberships.stream()
                .map(membership -> {
                    UserPublicProfile profile = profilesByUserId.get(membership.getUserId());
                    if (profile == null) {
                        throw new UserNotFoundException(membership.getUserId());
                    }
                    return new CommunityMemberDetails(membership, profile);
                })
                .toList();
    }
}
