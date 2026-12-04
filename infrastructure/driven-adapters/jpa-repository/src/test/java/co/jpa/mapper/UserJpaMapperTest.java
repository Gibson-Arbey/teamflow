package co.jpa.mapper;

import co.jpa.entity.UserJpaEntity;
import co.model.user.User;
import co.model.user.UserStatus;
import co.model.user.valueobject.Email;
import co.model.user.valueobject.Password;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;

class UserJpaMapperTest {

    @Test
    void mapsNullImageFromEntityToDomain() {
        UserJpaEntity entity = new UserJpaEntity(
                UUID.randomUUID(), "Alex", "alex@example.com", "encoded-password", UserStatus.ACTIVE, null
        );

        assertNull(UserJpaMapper.toDomain(entity).getUserImage());
    }

    @Test
    void mapsNullImageFromDomainToEntity() {
        User user = User.create(
                "Alex", new Email("alex@example.com"), new Password("encoded-password"), null
        );

        assertNull(UserJpaMapper.toEntity(user).getUserImage());
    }
}
