package co.api.room.response;

import co.model.room.RoomMembershipStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record RoomMembershipResponse(
        UUID id,
        UUID roomId,
        UUID membershipId,
        UUID userId,
        RoomMembershipStatus status,
        LocalDateTime createdAt,
        LocalDateTime joinedAt,
        LocalDateTime leftAt
) {
}
