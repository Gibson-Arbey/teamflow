package co.api.user.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(max = 255) String username,
        @Email @Size(max = 255) String email,
        @Size(max = 72) String password
) {
}
