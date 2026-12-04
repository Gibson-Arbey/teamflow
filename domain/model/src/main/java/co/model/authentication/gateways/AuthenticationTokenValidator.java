package co.model.authentication.gateways;

import co.model.authentication.AuthenticatedIdentity;

public interface AuthenticationTokenValidator {

    AuthenticatedIdentity validate(String token);
}
