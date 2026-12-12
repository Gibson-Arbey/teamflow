package co.model.room.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class RoomMembershipConflictException extends DomainException {

    public RoomMembershipConflictException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return "ROOM_MEMBERSHIP_CONFLICT";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.CONFLICT;
    }
}
