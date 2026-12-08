package co.usecase.user;

import co.model.exception.InvalidFieldException;
import co.model.exception.InfrastructureException;
import co.model.shared.FileLocation;
import co.model.shared.FileResource;
import co.model.user.User;
import co.model.user.gateways.PasswordEncoderRepository;
import co.model.user.gateways.UserImageRepository;
import co.model.user.gateways.UserRepository;
import co.model.user.valueobject.Email;
import co.model.user.valueobject.Password;
import co.usecase.user.command.UpdateUserCommand;
import co.usecase.user.exception.EmailAlreadyExistsException;
import co.usecase.user.exception.UserNotFoundException;
import co.usecase.user.policy.PasswordPolicy;
import lombok.RequiredArgsConstructor;

import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public class UpdateUserByIdUseCase {

    private static final Logger LOGGER = Logger.getLogger(UpdateUserByIdUseCase.class.getName());

    private final UserRepository userRepository;
    private final PasswordEncoderRepository passwordEncoderRepository;
    private final UserImageRepository userImageRepository;

    public User execute(UUID userId, UpdateUserCommand command, FileResource userImage) {
        if (userId == null || command == null) {
            throw new InvalidFieldException("User id and update command are required");
        }

        User currentUser = userRepository.findById(userId);
        if (currentUser == null) {
            throw new UserNotFoundException(userId);
        }

        String username = updateUsername(currentUser, command.username());
        Email email = updateEmail(currentUser, command.email());
        Password password = updatePassword(currentUser, command.password());

        String previousImageLocation = currentUser.getUserImage() == null
                ? null
                : currentUser.getUserImage().value();
        String uploadedImageLocation = userImage == null
                ? null
                : userImageRepository.upload(userImage);

        User updatedUser;
        try {
            FileLocation imageLocation = userImage == null
                    ? currentUser.getUserImage()
                    : new FileLocation(uploadedImageLocation);

            updatedUser = User.restore(
                    currentUser.getId(),
                    username,
                    email,
                    password,
                    currentUser.getStatus(),
                    imageLocation
            );
            updatedUser = userRepository.save(updatedUser);
        } catch (RuntimeException persistenceFailure) {
            if (userImage != null && !Objects.equals(previousImageLocation, uploadedImageLocation)) {
                deleteUploadedImage(uploadedImageLocation, persistenceFailure);
            }
            throw persistenceFailure;
        }

        if (userImage != null && previousImageLocation != null
                && !Objects.equals(previousImageLocation, uploadedImageLocation)) {
            try {
                userImageRepository.delete(previousImageLocation);
            } catch (InfrastructureException cleanupFailure) {
                LOGGER.log(Level.WARNING, "Could not remove the replaced profile image", cleanupFailure);
            }
        }

        return updatedUser;
    }

    private String updateUsername(User user, String requestedUsername) {
        if (requestedUsername == null) {
            return user.getUsername();
        }
        if (requestedUsername.isBlank()) {
            throw new InvalidFieldException("Username must not be empty");
        }
        if (requestedUsername.length() > 255) {
            throw new InvalidFieldException("Username must not exceed 255 characters");
        }
        return requestedUsername;
    }

    private Email updateEmail(User user, String requestedEmail) {
        if (requestedEmail == null) {
            return user.getEmail();
        }

        Email email = new Email(requestedEmail);
        if (!email.value().equals(user.getEmail().value()) && userRepository.existsByEmail(email.value())) {
            throw new EmailAlreadyExistsException("User with email " + email.value() + " already exists");
        }
        return email;
    }

    private Password updatePassword(User user, String requestedPassword) {
        if (requestedPassword == null) {
            return user.getPassword();
        }

        PasswordPolicy.validate(requestedPassword);
        return new Password(passwordEncoderRepository.encode(requestedPassword));
    }

    private void deleteUploadedImage(String location, RuntimeException originalFailure) {
        try {
            userImageRepository.delete(location);
        } catch (RuntimeException cleanupFailure) {
            if (cleanupFailure != originalFailure) {
                originalFailure.addSuppressed(cleanupFailure);
            }
        }
    }
}
