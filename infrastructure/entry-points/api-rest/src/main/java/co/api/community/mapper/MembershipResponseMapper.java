package co.api.community.mapper;

import co.api.community.response.MembershipResponse;
import co.model.membership.Membership;

public final class MembershipResponseMapper {

    private MembershipResponseMapper() {
    }

    public static MembershipResponse toResponse(Membership membership) {
        return new MembershipResponse(
                membership.getId(),
                membership.getUserId(),
                membership.getCommunityId(),
                membership.getRole(),
                membership.getStatus(),
                membership.getJoinedAt()
        );
    }
}
