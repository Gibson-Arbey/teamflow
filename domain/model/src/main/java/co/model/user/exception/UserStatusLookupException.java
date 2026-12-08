package co.model.user.exception;

import co.model.exception.ErrorTypeEnum;
import co.model.exception.InfrastructureException;

public class UserStatusLookupException extends InfrastructureException {

    public UserStatusLookupException(Throwable cause) {
        super("Unable to verify user account status", cause);
    }

    @Override
    public String getCode() {
        return "USER_STATUS_LOOKUP_FAILED";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.INTERNAL_SERVER_ERROR;
    }
}
