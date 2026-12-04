package co.model.exception;

public abstract class InfrastructureException extends RuntimeException {
    protected InfrastructureException(String message) {
        super(message);
    }

    protected InfrastructureException(String message, Throwable cause) {
        super(message, cause);
    }

    public abstract String getCode();

    public abstract ErrorTypeEnum getErrorType();
}
