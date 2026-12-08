package co.usecase.community.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class MembershipConflictException extends DomainException {

    public MembershipConflictException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return "MEMBERSHIP_CONFLICT";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.CONFLICT;
    }
}
