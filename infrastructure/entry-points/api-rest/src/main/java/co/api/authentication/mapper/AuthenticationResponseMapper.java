package co.api.authentication.mapper;

import co.api.authentication.response.AuthenticationResponse;
import co.model.authentication.Authentication;

public final class AuthenticationResponseMapper {

    private AuthenticationResponseMapper() {
    }

    public static AuthenticationResponse toResponse(Authentication authentication) {
        return new AuthenticationResponse(
                authentication.token(),
                authentication.userId(),
                authentication.username(),
                authentication.email()
        );
    }
}
