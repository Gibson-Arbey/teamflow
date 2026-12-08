package co.api.shared.converter;

import co.model.shared.FileResource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;

public class FileResourceConverter {

    public static FileResource toFileResource(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return null;
            }


            return new FileResource(
                file.getOriginalFilename(),
                file.getContentType(),
                file.getBytes()
            );
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read uploaded file", e);
        }
    }
}
