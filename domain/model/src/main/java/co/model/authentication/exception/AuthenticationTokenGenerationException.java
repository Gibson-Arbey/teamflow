package co.model.authentication.exception;

public class AuthenticationTokenGenerationException extends RuntimeException {

    public AuthenticationTokenGenerationException(Throwable cause) {
        super("Authentication token could not be generated", cause);
    }
}
