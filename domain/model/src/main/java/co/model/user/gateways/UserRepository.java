package co.model.user.gateways;

import co.model.user.User;
import co.model.user.UserPublicProfile;
import co.model.user.UserStatus;

import java.util.List;
import java.util.UUID;

public interface UserRepository {

    User save(User user);

    User findById(UUID id);

    User findByEmail(String email);

    List<UserPublicProfile> findPublicProfilesByIds(List<UUID> userIds);

    boolean existsById(UUID id);

    boolean isActive(UUID id);

    boolean existsByEmail(String email);

    void updateStatus(UUID id, UserStatus status);
}
