package co.model.authentication.gateways;

import java.util.UUID;

public interface AuthenticationTokenRepository {

    String generateToken(UUID userId);
}
