package co.model.room.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class RoomAccessDeniedException extends DomainException {

    public RoomAccessDeniedException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return "ROOM_ACCESS_DENIED";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.FORBIDDEN;
    }
}
