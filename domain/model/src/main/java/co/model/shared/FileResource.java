package co.model.shared;

import co.model.shared.exception.InvalidFileException;

public record FileResource(
        String filename,
        String contentType,
        byte[] content
) {
    public FileResource {
        if (filename == null || filename.isBlank()) {
            throw new InvalidFileException("Filename is required");
        }

        if (content == null || content.length == 0) {
            throw new InvalidFileException("File content is required");
        }

        if (contentType == null || contentType.isBlank()) {
            throw new InvalidFileException("Content type is required");
        }

        content = content.clone();
    }

    @Override
    public byte[] content() {
        return content.clone();
    }
}
