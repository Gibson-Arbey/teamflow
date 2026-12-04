package co.jpa.mapper;

import co.jpa.entity.UserJpaEntity;
import co.model.shared.FileLocation;
import co.model.user.User;
import co.model.user.valueobject.Email;
import co.model.user.valueobject.Password;

public class UserJpaMapper {

    public static User toDomain(UserJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return User.restore(
                entity.getId(),
                entity.getUsername(),
                new Email(entity.getEmail()),
                new Password(entity.getPassword()),
                entity.getStatus(),
                entity.getUserImage() == null ? null : new FileLocation(entity.getUserImage())
        );
    }

    public static UserJpaEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        return new UserJpaEntity(
                domain.getId(),
                domain.getUsername(),
                domain.getEmail().value(),
                domain.getPassword().value(),
                domain.getStatus(),
                domain.getUserImage() == null ? null : domain.getUserImage().value()
        );
    }
}
