package co.api.room.mapper;

import co.api.room.request.CreateRoomRequest;
import co.usecase.room.command.CreateRoomCommand;

public final class RoomRequestMapper {

    private RoomRequestMapper() {
    }

    public static CreateRoomCommand toCommand(CreateRoomRequest request) {
        return new CreateRoomCommand(
                request.name(),
                request.description(),
                request.communityId(),
                request.roomType().name()
        );
    }
}
