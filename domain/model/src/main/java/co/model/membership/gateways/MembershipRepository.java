package co.model.membership.gateways;

import co.model.membership.Membership;
import co.model.membership.MembershipStatus;

import java.util.List;
import java.util.UUID;

public interface MembershipRepository {

    Membership save(Membership membership);

    Membership transferOwnership(Membership formerOwner, Membership newOwner);

    Membership findByUserIdAndCommunityId(UUID userId, UUID communityId);

    boolean existsByUserIdAndCommunityId(UUID userId, UUID communityId);

    List<Membership> findByCommunityIdAndStatus(UUID communityId, MembershipStatus status);
}
