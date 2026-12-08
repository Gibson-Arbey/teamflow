package co.filestorage.adapter;

import co.model.shared.FileCategory;
import co.model.shared.FileResource;
import co.model.shared.exception.InvalidFileException;
import co.model.shared.gateways.FileResourceRepository;
import co.model.user.gateways.UserImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class UserImageStorageAdapter implements UserImageRepository {

    private final FileResourceRepository fileResourceRepository;

    @Override
    public String upload(FileResource image) {
        validateImage(image);
        return fileResourceRepository.upload(image, FileCategory.USER);
    }

    @Override
    public Optional<FileResource> download(String location) {
        return fileResourceRepository.download(location, FileCategory.USER)
                .map(image -> new FileResource(
                        image.filename(), contentTypeFor(image.filename()), image.content()
                ));
    }

    @Override
    public void delete(String location) {
        fileResourceRepository.delete(location, FileCategory.USER);
    }

    private void validateImage(FileResource image) {
        if (image == null) {
            throw new InvalidFileException("User image is required");
        }

        String extension = image.filename().contains(".")
                ? image.filename().substring(image.filename().lastIndexOf('.')).toLowerCase(Locale.ROOT)
                : "";
        byte[] bytes = image.content();

        boolean valid = switch (extension) {
            case ".png" -> hasPngSignature(bytes);
            case ".jpg", ".jpeg" -> hasJpegSignature(bytes);
            case ".gif" -> hasGifSignature(bytes);
            case ".webp" -> hasWebpSignature(bytes);
            default -> false;
        };

        if (!valid) {
            throw new InvalidFileException("User image must be a valid PNG, JPEG, GIF or WebP file");
        }
    }

    private boolean hasPngSignature(byte[] bytes) {
        byte[] signature = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
        return startsWith(bytes, signature);
    }

    private boolean hasJpegSignature(byte[] bytes) {
        return bytes.length >= 3 && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF;
    }

    private boolean hasGifSignature(byte[] bytes) {
        return startsWith(bytes, "GIF87a".getBytes(StandardCharsets.US_ASCII))
                || startsWith(bytes, "GIF89a".getBytes(StandardCharsets.US_ASCII));
    }

    private boolean hasWebpSignature(byte[] bytes) {
        return bytes.length >= 12 && startsWith(bytes, "RIFF".getBytes(StandardCharsets.US_ASCII))
                && new String(bytes, 8, 4, StandardCharsets.US_ASCII).equals("WEBP");
    }

    private boolean startsWith(byte[] value, byte[] prefix) {
        if (value.length < prefix.length) {
            return false;
        }
        for (int index = 0; index < prefix.length; index++) {
            if (value[index] != prefix[index]) {
                return false;
            }
        }
        return true;
    }

    private String contentTypeFor(String filename) {
        int extensionIndex = filename.lastIndexOf('.');
        if (extensionIndex < 0) {
            throw new InvalidFileException("Unsupported stored user image type");
        }
        String extension = filename.substring(extensionIndex).toLowerCase(Locale.ROOT);
        return switch (extension) {
            case ".png" -> "image/png";
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".gif" -> "image/gif";
            case ".webp" -> "image/webp";
            default -> throw new InvalidFileException("Unsupported stored user image type");
        };
    }
}
