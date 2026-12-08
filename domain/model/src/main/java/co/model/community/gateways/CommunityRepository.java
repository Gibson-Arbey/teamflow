package co.model.community.gateways;

import co.model.community.Community;
import co.model.membership.Membership;

import java.util.List;
import java.util.UUID;

public interface CommunityRepository {

    Community save(Community community);

    Community saveWithOwnerMembership(Community community, Membership ownerMembership);

    Community findById(UUID id);

    List<Community> findPublicCommunities();
}
