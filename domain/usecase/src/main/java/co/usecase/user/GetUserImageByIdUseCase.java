package co.usecase.user;

import co.model.exception.InvalidFieldException;
import co.model.shared.FileResource;
import co.model.user.User;
import co.model.user.gateways.UserImageRepository;
import co.model.user.gateways.UserRepository;
import co.usecase.user.exception.UserImageNotFoundException;
import co.usecase.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class GetUserImageByIdUseCase {

    private final UserRepository userRepository;
    private final UserImageRepository userImageRepository;

    public FileResource execute(UUID userId) {
        if (userId == null) {
            throw new InvalidFieldException("User id is required");
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            throw new UserNotFoundException(userId);
        }
        if (user.getUserImage() == null) {
            throw new UserImageNotFoundException(userId);
        }

        return userImageRepository.download(user.getUserImage().value())
                .orElseThrow(() -> new UserImageNotFoundException(userId));
    }
}
