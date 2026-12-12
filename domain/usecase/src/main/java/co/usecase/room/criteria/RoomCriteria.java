package co.usecase.room.criteria;

import co.model.room.RoomStatus;

import java.util.UUID;

public record RoomCriteria(UUID communityId, String name, RoomStatus status) {

    public RoomCriteria(
            UUID communityId,
            String name,
            String status
    ) {
        this(
                communityId,
                name != null ? name : "",
                status != null ? RoomStatus.valueOf(status.toUpperCase()) : null
        );
    }
}
