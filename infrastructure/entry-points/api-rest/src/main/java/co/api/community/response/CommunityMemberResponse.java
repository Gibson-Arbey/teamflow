package co.api.community.response;

import co.model.membership.CommunityRole;
import co.model.membership.MembershipStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommunityMemberResponse(
        UUID id,
        UUID userId,
        UUID communityId,
        String username,
        String imageUrl,
        CommunityRole role,
        MembershipStatus status,
        LocalDateTime joinedAt
) {
}
