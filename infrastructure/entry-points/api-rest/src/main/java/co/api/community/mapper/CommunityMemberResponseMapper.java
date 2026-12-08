package co.api.community.mapper;

import co.api.community.response.CommunityMemberResponse;
import co.api.config.ApiPath;
import co.model.membership.Membership;
import co.usecase.community.CommunityMemberDetails;

public final class CommunityMemberResponseMapper {

    private CommunityMemberResponseMapper() {
    }

    public static CommunityMemberResponse toResponse(CommunityMemberDetails details) {
        Membership membership = details.membership();
        String imageUrl = details.profile().imageLocation() == null
                ? null
                : "/" + ApiPath.ROUTE_USER + "/" + membership.getUserId() + "/image";
        return new CommunityMemberResponse(
                membership.getId(),
                membership.getUserId(),
                membership.getCommunityId(),
                details.profile().username(),
                imageUrl,
                membership.getRole(),
                membership.getStatus(),
                membership.getJoinedAt()
        );
    }
}
