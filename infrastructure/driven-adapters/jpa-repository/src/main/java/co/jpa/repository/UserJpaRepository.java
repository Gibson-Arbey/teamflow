package co.jpa.repository;

import co.jpa.entity.UserJpaEntity;
import co.jpa.projection.UserProfileProjection;
import co.model.user.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<UserJpaEntity, UUID> {

    UserJpaEntity findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByIdAndStatus(UUID id, UserStatus status);

    @Query("select u.id as userId, u.username as username, u.userImage as imageLocation "
            + "from UserJpaEntity u where u.id in :userIds")
    List<UserProfileProjection> findPublicProfilesByIdIn(@Param("userIds") Collection<UUID> userIds);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update UserJpaEntity u set u.status = :status where u.id = :id")
    int updateStatusById(@Param("id") UUID id, @Param("status") UserStatus status);
}
