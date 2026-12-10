package co.api.room.mapper;

import co.api.room.response.RoomResponse;
import co.model.room.Room;

public final class RoomResponseMapper {

    private RoomResponseMapper() {
    }

    public static RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getCommunityId(),
                room.getName(),
                room.getDescription(),
                room.getUserId(),
                room.getType(),
                room.getStatus()
        );
    }
}
