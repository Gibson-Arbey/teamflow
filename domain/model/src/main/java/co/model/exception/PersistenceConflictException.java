package co.model.exception;

public class PersistenceConflictException extends InfrastructureException {

    public PersistenceConflictException(Throwable cause) {
        super("Persistence constraint conflict", cause);
    }

    @Override
    public String getCode() {
        return "PERSISTENCE_CONFLICT";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.CONFLICT;
    }
}
