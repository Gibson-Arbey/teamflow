package co.api.community.response;

import co.model.membership.CommunityRole;
import co.model.membership.MembershipStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record MembershipResponse(
        UUID id,
        UUID userId,
        UUID communityId,
        CommunityRole role,
        MembershipStatus status,
        LocalDateTime joinedAt
) {
}
