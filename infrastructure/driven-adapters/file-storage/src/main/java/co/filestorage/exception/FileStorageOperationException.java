package co.filestorage.exception;

import co.model.exception.ErrorTypeEnum;
import co.model.exception.InfrastructureException;

public class FileStorageOperationException extends InfrastructureException {

    public FileStorageOperationException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public String getCode() {
        return "FILE_STORAGE_OPERATION";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.INTERNAL_SERVER_ERROR;
    }
}
