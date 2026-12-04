package co.filestorage.adapter;

import co.filestorage.config.FileStorageProperties;
import co.filestorage.exception.FileStorageOperationException;
import co.filestorage.exception.InvalidFileStorageException;
import co.filestorage.util.FileUtil;
import co.model.shared.FileCategory;
import co.model.shared.FileResource;
import co.model.shared.gateways.FileResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FileStorageAdapter implements FileResourceRepository {

    private final FileStorageProperties properties;

    @Override
    public String upload(FileResource file, FileCategory category) {
        if (file == null) {
            throw new InvalidFileStorageException("File must not be null");
        }

        try {
            Path directory = FileUtil.getDirectory(properties, category);
            String filename = UUID.randomUUID() + FileUtil.getExtension(file.filename());
            Path target = directory.resolve(filename).normalize();

            if (!target.startsWith(directory)) {
                throw new InvalidFileStorageException("Invalid generated file location");
            }

            Files.createDirectories(directory);
            Files.write(target, file.content(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);

            return filename;
        } catch (IOException | SecurityException e) {
            throw new FileStorageOperationException("Error storing file", e);
        }
    }

    @Override
    public void delete(String fileLocation, FileCategory category) {
        try {
            Path directory = FileUtil.getDirectory(properties, category);
            Path relativeLocation = parseRelativeLocation(fileLocation);
            Path target = directory.resolve(relativeLocation).normalize();

            if (!target.startsWith(directory) || !directory.equals(target.getParent())) {
                throw new InvalidFileStorageException("Invalid file location");
            }

            Files.deleteIfExists(target);
        } catch (IOException | SecurityException e) {
            throw new FileStorageOperationException("Error deleting file", e);
        }
    }

    private Path parseRelativeLocation(String fileLocation) {
        if (fileLocation == null || fileLocation.isBlank()
                || fileLocation.contains("/") || fileLocation.contains("\\")
                || fileLocation.contains(":")) {
            throw new InvalidFileStorageException("Invalid file location");
        }

        try {
            Path location = Path.of(fileLocation);
            if (location.isAbsolute() || location.getNameCount() != 1
                    || ".".equals(fileLocation) || "..".equals(fileLocation)) {
                throw new InvalidFileStorageException("Invalid file location");
            }
            return location;
        } catch (InvalidPathException e) {
            throw new InvalidFileStorageException("Invalid file location", e);
        }
    }
}
