package co.usecase.authentication;

import co.model.authentication.Authentication;
import co.model.authentication.gateways.AuthenticationTokenRepository;
import co.model.exception.InvalidFieldException;
import co.model.user.User;
import co.model.user.UserStatus;
import co.model.user.gateways.PasswordEncoderRepository;
import co.model.user.gateways.UserRepository;
import co.model.user.valueobject.Email;
import co.usecase.authentication.command.LoginCommand;
import co.usecase.authentication.exception.InvalidCredentialsException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoderRepository passwordEncoderRepository;
    private final AuthenticationTokenRepository authenticationTokenRepository;

    public Authentication execute(LoginCommand command) {
        if (command == null) {
            throw new InvalidFieldException("Login details are required");
        }
        Email email = new Email(command.email());
        User user = userRepository.findByEmail(email.value());

        if (command.password() == null || command.password().isBlank()
                || user == null || user.getStatus() != UserStatus.ACTIVE
                || !passwordEncoderRepository.matches(command.password(), user.getPassword().value())) {
            throw new InvalidCredentialsException();
        }

        String token = authenticationTokenRepository.generateToken(user.getId());
        return new Authentication(user.getId(), user.getUsername(), user.getEmail().value(), token);
    }
}
