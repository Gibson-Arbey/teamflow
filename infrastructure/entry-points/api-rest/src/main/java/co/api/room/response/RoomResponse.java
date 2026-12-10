package co.api.room.response;

import co.model.room.RoomStatus;
import co.model.room.RoomType;

import java.util.UUID;

public record RoomResponse(
        UUID id,
        UUID communityId,
        String name,
        String description,
        UUID createdByUserId,
        RoomType type,
        RoomStatus status
) {
}
