package co.usecase.authentication.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }

    @Override
    public String getCode() {
        return "INVALID_CREDENTIALS";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.UNAUTHORIZED;
    }
}
