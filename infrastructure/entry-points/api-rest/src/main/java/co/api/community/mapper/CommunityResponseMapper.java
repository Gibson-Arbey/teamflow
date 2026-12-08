package co.api.community.mapper;

import co.api.community.response.CommunityResponse;
import co.model.community.Community;

public final class CommunityResponseMapper {

    private CommunityResponseMapper() {
    }

    public static CommunityResponse toResponse(Community community) {
        return new CommunityResponse(
                community.getId(),
                community.getName(),
                community.getDescription(),
                community.getVisibility(),
                community.getCreatedAt(),
                community.getUpdatedAt()
        );
    }
}
