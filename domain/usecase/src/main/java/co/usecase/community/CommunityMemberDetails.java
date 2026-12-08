package co.usecase.community;

import co.model.membership.Membership;
import co.model.user.UserPublicProfile;

public record CommunityMemberDetails(Membership membership, UserPublicProfile profile) {
}
