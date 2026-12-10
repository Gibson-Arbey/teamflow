package co.model.membership.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class UserNotMemberOfCommunityException extends DomainException {
    public UserNotMemberOfCommunityException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return "USER_NOT_MEMBER_OF_COMMUNITY";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.VALIDATION;
    }
}
