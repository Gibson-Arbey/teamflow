package co.model.user.valueobject;

import co.model.user.exception.InvalidEmailException;

public class Email {

    private static final int MAX_LENGTH = 255;

    private static final String EMAIL_REGEX =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private final String value;

    public Email(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidEmailException("Email must not be empty");
        }
        if (!value.matches(EMAIL_REGEX)) {
            throw new InvalidEmailException("Invalid email format");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidEmailException("Email must not exceed 255 characters");
        }
        this.value = value;
    }

    public String value() {
        return value;
    }
}
