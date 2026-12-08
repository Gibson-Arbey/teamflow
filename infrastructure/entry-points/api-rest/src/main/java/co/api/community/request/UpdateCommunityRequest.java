package co.api.community.request;

import co.model.community.CommunityVisibility;
import jakarta.validation.constraints.Size;

public record UpdateCommunityRequest(
        @Size(max = 255) String name,
        @Size(max = 255) String description,
        CommunityVisibility visibility
) {
}
