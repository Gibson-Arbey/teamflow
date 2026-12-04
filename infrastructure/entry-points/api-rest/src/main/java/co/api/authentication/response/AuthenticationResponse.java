package co.api.authentication.response;

import java.util.UUID;

public record AuthenticationResponse(String token, UUID userId, String username, String email) {
}
