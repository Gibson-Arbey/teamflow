package co.usecase.user.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

import java.util.UUID;

public class UserImageNotFoundException extends DomainException {

    public UserImageNotFoundException(UUID userId) {
        super("User image for user " + userId + " was not found");
    }

    @Override
    public String getCode() {
        return "USER_IMAGE_NOT_FOUND";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.NOT_FOUND;
    }
}
