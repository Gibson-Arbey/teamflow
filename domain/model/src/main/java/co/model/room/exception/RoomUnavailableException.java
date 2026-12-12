package co.model.room.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class RoomUnavailableException extends DomainException {

    public RoomUnavailableException() {
        super("Room is not active");
    }

    @Override
    public String getCode() {
        return "ROOM_NOT_ACTIVE";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.CONFLICT;
    }
}
