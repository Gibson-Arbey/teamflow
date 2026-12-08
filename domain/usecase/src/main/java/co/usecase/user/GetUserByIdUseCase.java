package co.usecase.user;

import co.model.exception.InvalidFieldException;
import co.model.user.User;
import co.model.user.gateways.UserRepository;
import co.usecase.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class GetUserByIdUseCase {

    private  final UserRepository userRepository;

    public User execute(UUID userId) {
        if (userId == null) {
            throw new InvalidFieldException("User id is required");
        }
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new UserNotFoundException(userId);
        }
        return user;
    }
}
