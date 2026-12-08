package co.model.user;

import co.model.shared.FileLocation;

import java.util.UUID;

public record UserPublicProfile(UUID userId, String username, FileLocation imageLocation) {
}
