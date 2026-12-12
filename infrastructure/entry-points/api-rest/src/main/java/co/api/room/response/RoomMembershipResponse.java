package co.api.room.response;

import co.model.room.RoomMembershipStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record RoomMembershipResponse(
        UUID id,
        UUID roomId,
        UUID userId,
        RoomMembershipStatus status,
        LocalDateTime joinedAt,
        LocalDateTime leftAt
) {
}
