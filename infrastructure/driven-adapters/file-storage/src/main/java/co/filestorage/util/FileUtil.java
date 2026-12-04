package co.filestorage.util;

import co.filestorage.config.FileStorageProperties;
import co.filestorage.exception.InvalidFileStorageException;
import co.model.shared.FileCategory;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.file.Path;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FileUtil {

    public static String getExtension(String filename) {
        int index = filename.lastIndexOf('.');

        if (index <= 0 || index == filename.length() - 1) {
            return "";
        }

        String extension = filename.substring(index);
        return extension.matches("\\.[A-Za-z0-9]{1,16}") ? extension : "";
    }

    public static Path getDirectory(FileStorageProperties properties, FileCategory category) {
        if (properties == null || properties.paths() == null || category == null) {
            throw new InvalidFileStorageException("File storage paths and category must be configured");
        }

        Map<String, Path> paths = properties.paths();
        Path directory = paths.get(category.getStorageKey());

        if (directory == null) {
            throw new InvalidFileStorageException(
                    "Storage path not configured for " + category
            );
        }

        return directory.toAbsolutePath().normalize();
    }
}
