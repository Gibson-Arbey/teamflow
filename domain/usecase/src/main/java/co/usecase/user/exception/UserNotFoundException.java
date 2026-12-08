package co.usecase.user.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

import java.util.UUID;

public class UserNotFoundException extends DomainException {

    public UserNotFoundException(UUID userId) {
        super("User with id " + userId + " was not found");
    }

    @Override
    public String getCode() {
        return "USER_NOT_FOUND";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.NOT_FOUND;
    }
}
