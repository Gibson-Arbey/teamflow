package co.usecase.user;

import co.model.shared.FileLocation;
import co.model.shared.FileResource;
import co.model.exception.InvalidFieldException;
import co.model.user.User;
import co.model.user.gateways.PasswordEncoderRepository;
import co.model.user.gateways.UserImageRepository;
import co.model.user.gateways.UserRepository;
import co.model.user.valueobject.Email;
import co.model.user.valueobject.Password;
import co.usecase.user.command.RegisterUserCommand;
import co.usecase.user.exception.EmailAlreadyExistsException;
import co.usecase.user.policy.PasswordPolicy;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoderRepository passwordEncoderRepository;
    private final UserImageRepository userImageRepository;

    public User execute(RegisterUserCommand command, FileResource userImage){
        if (command == null) {
            throw new InvalidFieldException("Registration details are required");
        }
        if (command.username() == null || command.username().isBlank()) {
            throw new InvalidFieldException("Username must not be empty");
        }
        if (command.username().length() > 255) {
            throw new InvalidFieldException("Username must not exceed 255 characters");
        }
        // Validaciones de dominio
        Email email = new Email(command.email());
        if (userRepository.existsByEmail(email.value())) {
            throw new EmailAlreadyExistsException("User with email " + email.value() + " already exists");
        }
        PasswordPolicy.validate(command.password());
        Password password = new Password(passwordEncoderRepository.encode(command.password()));

        // Guardar la imagen del usuario y obtener la ubicación del archivo
        String imageLocation = uploadImage(userImage);

        try {
            FileLocation userImageLocation = userImage == null ? null : new FileLocation(imageLocation);
            User user = User.create(
                    command.username(),
                    email,
                    password,
                    userImageLocation
            );
            return userRepository.save(user);
        } catch (RuntimeException exception) {
            if (userImage != null) {
                deleteUploadedImage(imageLocation, exception);
            }
            throw exception;
        }

    }

    private String uploadImage(FileResource image) {
        if (image == null) {
            return null;
        }

        return userImageRepository.upload(image);
    }

    private void deleteUploadedImage(String imageLocation, RuntimeException originalException) {
        try {
            userImageRepository.delete(imageLocation);
        } catch (RuntimeException cleanupException) {
            if (cleanupException != originalException) {
                originalException.addSuppressed(cleanupException);
            }
        }
    }
}
