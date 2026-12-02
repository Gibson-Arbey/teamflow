package co.model.shared.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class InvalidFileException extends DomainException {
    public InvalidFileException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return "INVALID_FILE";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.VALIDATION;
    }
}
