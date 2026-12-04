package co.model.authentication;

import java.util.UUID;

public record Authentication(UUID userId, String username, String email, String token) {
}
