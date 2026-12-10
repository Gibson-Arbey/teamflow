package co.jpa.adapter;

import co.jpa.mapper.UserJpaMapper;
import co.jpa.repository.UserJpaRepository;
import co.jpa.projection.UserProfileProjection;
import co.model.shared.FileLocation;
import co.model.user.User;
import co.model.user.UserPublicProfile;
import co.model.user.UserStatus;
import co.model.exception.PersistenceConflictException;
import co.model.user.exception.UserStatusLookupException;
import co.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserJpaAdapter implements UserRepository {

    private final UserJpaRepository userJpaRepository;

    @Override
    @Transactional
    public User save(User user) {
        try {
            return UserJpaMapper.toDomain(userJpaRepository.saveAndFlush(UserJpaMapper.toEntity(user)));
        } catch (DataIntegrityViolationException exception) {
            throw new PersistenceConflictException(exception);
        }
    }

    @Override
    public User findById(UUID id) {
        return UserJpaMapper.toDomain(userJpaRepository.findById(id).orElse(null));
    }

    @Override
    public User findByEmail(String email) {
        return UserJpaMapper.toDomain(userJpaRepository.findByEmail(email));
    }

    @Override
    public List<UserPublicProfile> findPublicProfilesByIds(List<UUID> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        return userJpaRepository.findPublicProfilesByIdIn(userIds).stream()
                .map(this::toPublicProfile)
                .toList();
    }

    private UserPublicProfile toPublicProfile(UserProfileProjection projection) {
        return new UserPublicProfile(
                projection.getUserId(),
                projection.getUsername(),
                projection.getImageLocation() == null || projection.getImageLocation().isBlank()
                        ? null
                        : new FileLocation(projection.getImageLocation())
        );
    }

    @Override
    public boolean existsById(UUID id) {
        return userJpaRepository.existsById(id);
    }

    @Override
    public boolean isActive(UUID id) {
        try {
            return userJpaRepository.existsByIdAndStatus(id, UserStatus.ACTIVE);
        } catch (DataAccessException exception) {
            throw new UserStatusLookupException(exception);
        }
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public void updateStatus(UUID id, UserStatus status) {
        userJpaRepository.updateStatusById(id, status);
    }
}
