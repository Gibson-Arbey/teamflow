package co.filestorage.adapter;

import co.filestorage.config.FileStorageProperties;
import co.filestorage.exception.FileStorageOperationException;
import co.filestorage.exception.InvalidFileStorageException;
import co.model.shared.FileCategory;
import co.model.shared.FileResource;
import co.model.shared.gateways.FileResourceRepository;
import co.model.user.gateways.UserImageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileStorageAdapterTest {

    @TempDir
    Path temporaryDirectory;

    private FileStorageProperties properties;
    private FileStorageAdapter adapter;

    @BeforeEach
    void setUp() {
        properties = new FileStorageProperties(Map.of("users", temporaryDirectory.resolve("users")));
        adapter = new FileStorageAdapter(properties);
    }

    @Test
    void uploadsWithUniqueRelativeNameAndDeletesFile() throws IOException {
        byte[] content = {1, 2, 3};
        FileResource file = new FileResource("profile.png", "image/png", content);

        String location = adapter.upload(file, FileCategory.USER);
        String secondLocation = adapter.upload(file, FileCategory.USER);
        Path directory = temporaryDirectory.resolve("users");
        Path storedFile = directory.resolve(location);

        assertFalse(Path.of(location).isAbsolute());
        assertFalse(location.equals(secondLocation));
        assertTrue(location.endsWith(".png"));
        assertDoesNotThrow(() -> UUID.fromString(location.substring(0, location.length() - ".png".length())));
        assertArrayEquals(content, Files.readAllBytes(storedFile));

        adapter.delete(location, FileCategory.USER);

        assertFalse(Files.exists(storedFile));
        adapter.delete(secondLocation, FileCategory.USER);
    }

    @Test
    void rejectsPathTraversalOnDelete() {
        assertThrows(
                InvalidFileStorageException.class,
                () -> adapter.delete("..\\outside.txt", FileCategory.USER)
        );
    }

    @Test
    void reportsIoFailureAsStorageOperationExceptionAndKeepsCause() throws IOException {
        Path nonDirectory = temporaryDirectory.resolve("not-a-directory");
        Files.writeString(nonDirectory, "file");
        properties = new FileStorageProperties(Map.of("users", nonDirectory));
        adapter = new FileStorageAdapter(properties);

        FileStorageOperationException exception = assertThrows(
                FileStorageOperationException.class,
                () -> adapter.upload(new FileResource("profile.png", "image/png", new byte[]{1}), FileCategory.USER)
        );

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof IOException);
    }

    @Test
    void userImageAdapterDelegatesWithUserCategory() {
        FileResourceRepository genericRepository = mock(FileResourceRepository.class);
        UserImageRepository userImageRepository = new UserImageStorageAdapter(genericRepository);
        FileResource file = new FileResource("profile.png", "image/png",
                new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A});
        String location = "550e8400-e29b-41d4-a716-446655440000.png";
        when(genericRepository.upload(file, FileCategory.USER)).thenReturn(location);

        assertEquals(location, userImageRepository.upload(file));
        userImageRepository.delete(location);

        verify(genericRepository).upload(file, FileCategory.USER);
        verify(genericRepository).delete(location, FileCategory.USER);
    }
}
