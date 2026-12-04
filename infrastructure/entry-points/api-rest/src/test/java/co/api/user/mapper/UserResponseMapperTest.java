package co.api.user.mapper;

import co.api.user.response.UserResponse;
import co.model.user.User;
import co.model.user.valueobject.Email;
import co.model.user.valueobject.Password;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;

class UserResponseMapperTest {

    @Test
    void mapsMissingImageAsNullLocation() {
        User user = User.create(
                "Alex", new Email("alex@example.com"), new Password("encoded-password"), null
        );

        UserResponse response = UserResponseMapper.toResponse(user);

        assertNull(response.imageLocation());
    }
}
