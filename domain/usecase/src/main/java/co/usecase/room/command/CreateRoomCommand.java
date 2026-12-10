package co.usecase.room.command;

import java.util.UUID;

public record CreateRoomCommand(
        String name,
        String description,
        UUID communityId,
        String roomType) {
}
