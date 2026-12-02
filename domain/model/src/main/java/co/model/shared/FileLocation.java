package co.model.shared;

import co.model.shared.exception.InvalidFileException;

public record FileLocation(String value) {
    public FileLocation {
        if (value == null || value.isBlank()) {
            throw new InvalidFileException("File location must not be null or empty");
        }
    }
}
