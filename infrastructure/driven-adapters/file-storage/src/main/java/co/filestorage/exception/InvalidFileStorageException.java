package co.filestorage.exception;

import co.model.exception.ErrorTypeEnum;
import co.model.exception.InfrastructureException;

public class InvalidFileStorageException extends InfrastructureException {
    public InvalidFileStorageException(String message) {
        super(message);
    }

    public InvalidFileStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String getCode() {
        return "FILE_STORAGE";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.VALIDATION;
    }
}
