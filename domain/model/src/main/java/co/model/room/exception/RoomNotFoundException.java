package co.model.room.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

import java.util.UUID;

public class RoomNotFoundException extends DomainException {

    public RoomNotFoundException(UUID roomId) {
        super("Room not found: " + roomId);
    }

    @Override
    public String getCode() {
        return "ROOM_NOT_FOUND";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.NOT_FOUND;
    }
}
