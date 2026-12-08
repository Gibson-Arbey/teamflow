package co.api.community.response;

import co.model.community.CommunityVisibility;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommunityResponse(
        UUID id,
        String name,
        String description,
        CommunityVisibility visibility,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
