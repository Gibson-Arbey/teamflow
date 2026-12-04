package co.model.authentication.exception;

public class AuthenticationTokenValidationException extends RuntimeException {

    private final Reason reason;

    public AuthenticationTokenValidationException(Reason reason, Throwable cause) {
        super("Authentication token is invalid or expired", cause);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }

    public enum Reason {
        INVALID,
        EXPIRED
    }
}
