package co.usecase.authentication;

import co.model.authentication.Authentication;
import co.model.authentication.gateways.AuthenticationTokenRepository;
import co.model.user.User;
import co.model.user.UserStatus;
import co.model.user.gateways.PasswordEncoderRepository;
import co.model.user.gateways.UserRepository;
import co.model.user.valueobject.Email;
import co.model.user.valueobject.Password;
import co.usecase.authentication.command.LoginCommand;
import co.usecase.authentication.exception.InvalidCredentialsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginUseCaseTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoderRepository passwordEncoderRepository = mock(PasswordEncoderRepository.class);
    private final AuthenticationTokenRepository tokenRepository = mock(AuthenticationTokenRepository.class);
    private final LoginUseCase useCase = new LoginUseCase(
            userRepository,
            passwordEncoderRepository,
            tokenRepository
    );

    private final LoginCommand command = new LoginCommand("alex@example.com", "CorrectPass1!");
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        when(userRepository.findByEmail(command.email())).thenReturn(activeUser());
        when(passwordEncoderRepository.matches(command.password(), "encoded-password")).thenReturn(true);
        when(tokenRepository.generateToken(userId)).thenReturn("signed.jwt.token");
    }

    @Test
    void returnsTokenAndPublicUserDetailsForValidCredentials() {
        Authentication authentication = useCase.execute(command);

        assertEquals("signed.jwt.token", authentication.token());
        assertEquals(userId, authentication.userId());
        assertEquals("Alex", authentication.username());
        assertEquals(command.email(), authentication.email());
        verify(tokenRepository).generateToken(userId);
    }

    @Test
    void rejectsUnknownUserWithoutRevealingWhetherEmailExists() {
        when(userRepository.findByEmail(command.email())).thenReturn(null);

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> useCase.execute(command)
        );

        assertEquals("Invalid email or password", exception.getMessage());
        verify(tokenRepository, never()).generateToken(userId);
    }

    @Test
    void rejectsIncorrectPasswordWithSamePublicError() {
        when(passwordEncoderRepository.matches(command.password(), "encoded-password")).thenReturn(false);

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> useCase.execute(command)
        );

        assertEquals("Invalid email or password", exception.getMessage());
        verify(tokenRepository, never()).generateToken(userId);
    }

    @Test
    void rejectsInactiveUser() {
        User inactiveUser = User.restore(
                userId,
                "Alex",
                new Email(command.email()),
                new Password("encoded-password"),
                UserStatus.INACTIVE,
                null
        );
        when(userRepository.findByEmail(command.email())).thenReturn(inactiveUser);

        assertThrows(InvalidCredentialsException.class, () -> useCase.execute(command));

        verify(passwordEncoderRepository, never()).matches(command.password(), "encoded-password");
        verify(tokenRepository, never()).generateToken(userId);
    }

    private User activeUser() {
        return User.restore(
                userId,
                "Alex",
                new Email(command.email()),
                new Password("encoded-password"),
                UserStatus.ACTIVE,
                null
        );
    }
}
