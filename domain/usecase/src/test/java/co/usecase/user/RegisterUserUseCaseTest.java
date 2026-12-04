package co.usecase.user;

import co.model.shared.FileLocation;
import co.model.shared.FileResource;
import co.model.shared.exception.InvalidFileException;
import co.model.user.User;
import co.model.user.gateways.PasswordEncoderRepository;
import co.model.user.gateways.UserImageRepository;
import co.model.user.gateways.UserRepository;
import co.usecase.user.command.RegisterUserCommand;
import co.usecase.user.exception.EmailAlreadyExistsException;
import co.model.user.exception.InvalidEmailException;
import co.usecase.user.exception.InvalidPasswordException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

class RegisterUserUseCaseTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoderRepository passwordEncoderRepository = mock(PasswordEncoderRepository.class);
    private final UserImageRepository userImageRepository = mock(UserImageRepository.class);
    private final RegisterUserUseCase useCase = new RegisterUserUseCase(
            userRepository,
            passwordEncoderRepository,
            userImageRepository
    );

    private final RegisterUserCommand command = new RegisterUserCommand(
            "Alex",
            "alex@example.com",
            "StrongPass1!"
    );
    private final FileResource image = new FileResource("avatar.png", "image/png", new byte[]{1, 2, 3});

    @BeforeEach
    void setUp() {
        when(userRepository.existsByEmail(command.email())).thenReturn(false);
        when(passwordEncoderRepository.encode(command.password())).thenReturn("encoded-password");
    }

    @Test
    void registersUserWithoutImage() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = useCase.execute(command, null);

        assertNull(user.getUserImage());
        verify(userRepository).save(any(User.class));
        verify(userImageRepository, never()).upload(any(FileResource.class));
        verify(userImageRepository, never()).delete(any());
    }

    @Test
    void uploadsOptionalImageBeforePersistingUser() {
        when(userImageRepository.upload(image)).thenReturn("550e8400-e29b-41d4-a716-446655440000.png");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = useCase.execute(command, image);

        assertEquals("550e8400-e29b-41d4-a716-446655440000.png", user.getUserImage().value());
        verify(userImageRepository).upload(image);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deletesUploadedImageWhenUserPersistenceFails() {
        String location = "550e8400-e29b-41d4-a716-446655440000.png";
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");
        when(userImageRepository.upload(image)).thenReturn(location);
        when(userRepository.save(any(User.class))).thenThrow(persistenceFailure);

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> useCase.execute(command, image)
        );

        assertSame(persistenceFailure, actual);
        verify(userImageRepository).delete(location);
    }

    @Test
    void retainsPersistenceFailureAndSuppressesCleanupFailure() {
        String location = "550e8400-e29b-41d4-a716-446655440000.png";
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");
        IllegalArgumentException cleanupFailure = new IllegalArgumentException("storage unavailable");
        when(userImageRepository.upload(image)).thenReturn(location);
        when(userRepository.save(any(User.class))).thenThrow(persistenceFailure);
        doThrow(cleanupFailure).when(userImageRepository).delete(location);

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> useCase.execute(command, image)
        );

        assertSame(persistenceFailure, actual);
        assertEquals(1, actual.getSuppressed().length);
        assertSame(cleanupFailure, actual.getSuppressed()[0]);
    }

    @Test
    void rejectsMissingLocationReturnedForProvidedImageAndAttemptsCleanup() {
        when(userImageRepository.upload(image)).thenReturn(null);

        assertThrows(InvalidFileException.class, () -> useCase.execute(command, image));

        verify(userImageRepository).delete(null);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsExistingEmailBeforeEncodingOrUploadingImage() {
        when(userRepository.existsByEmail(command.email())).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> useCase.execute(command, image));

        verifyNoInteractions(passwordEncoderRepository, userImageRepository);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void validatesEmailAndPasswordBeforeEncodingOrUploadingImage() {
        RegisterUserCommand invalidEmail = new RegisterUserCommand(
                command.username(), "invalid-email", command.password()
        );
        assertThrows(InvalidEmailException.class, () -> useCase.execute(invalidEmail, image));

        RegisterUserCommand invalidPassword = new RegisterUserCommand(
                command.username(), command.email(), "weak"
        );
        assertThrows(InvalidPasswordException.class, () -> useCase.execute(invalidPassword, image));

        verifyNoInteractions(passwordEncoderRepository, userImageRepository);
    }
}
