package co.security.adapter;

import co.model.authentication.AuthenticatedIdentity;
import co.model.authentication.exception.AuthenticationTokenGenerationException;
import co.model.authentication.exception.AuthenticationTokenValidationException;
import co.model.authentication.exception.AuthenticationTokenValidationException.Reason;
import co.model.authentication.gateways.AuthenticationTokenRepository;
import co.model.authentication.gateways.AuthenticationTokenValidator;
import co.security.config.JwtProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtAuthenticationTokenAdapter implements AuthenticationTokenRepository, AuthenticationTokenValidator {

    private final String issuer;
    private final Duration accessTokenTtl;
    private final Algorithm algorithm;

    public JwtAuthenticationTokenAdapter(JwtProperties properties) {
        if (properties.issuer() == null || properties.issuer().isBlank()) {
            throw new IllegalStateException("security.jwt.issuer must be configured");
        }
        if (properties.accessTokenTtl() == null || properties.accessTokenTtl().isZero()
                || properties.accessTokenTtl().isNegative()) {
            throw new IllegalStateException("security.jwt.access-token-ttl must be positive");
        }
        if (properties.secretBase64() == null || properties.secretBase64().isBlank()) {
            throw new IllegalStateException("security.jwt.secret-base64 must be configured");
        }

        byte[] secret;
        try {
            secret = Base64.getDecoder().decode(properties.secretBase64());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("security.jwt.secret-base64 must be valid Base64", exception);
        }
        if (secret.length < 32) {
            throw new IllegalStateException("security.jwt.secret-base64 must decode to at least 32 bytes");
        }

        this.issuer = properties.issuer();
        this.accessTokenTtl = properties.accessTokenTtl();
        this.algorithm = Algorithm.HMAC256(secret);
    }

    @Override
    public String generateToken(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required to create an authentication token");
        }

        Instant issuedAt = Instant.now();
        try {
            return JWT.create()
                    .withIssuer(issuer)
                    .withSubject(userId.toString())
                    .withIssuedAt(Date.from(issuedAt))
                    .withExpiresAt(Date.from(issuedAt.plus(accessTokenTtl)))
                    .withJWTId(UUID.randomUUID().toString())
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new AuthenticationTokenGenerationException(exception);
        }
    }

    @Override
    public AuthenticatedIdentity validate(String token) {
        if (token == null || token.isBlank()) {
            throw new AuthenticationTokenValidationException(
                    Reason.INVALID,
                    new IllegalArgumentException("Token must not be blank")
            );
        }

        DecodedJWT decodedToken;
        try {
            decodedToken = JWT.require(algorithm)
                    .withIssuer(issuer)
                    .build()
                    .verify(token);
        } catch (TokenExpiredException exception) {
            throw new AuthenticationTokenValidationException(Reason.EXPIRED, exception);
        } catch (JWTVerificationException | IllegalArgumentException exception) {
            throw new AuthenticationTokenValidationException(Reason.INVALID, exception);
        }

        if (decodedToken.getSubject() == null || decodedToken.getIssuedAt() == null
                || decodedToken.getExpiresAt() == null) {
            throw new AuthenticationTokenValidationException(
                    Reason.INVALID,
                    new IllegalArgumentException("Token is missing required claims")
            );
        }

        if (decodedToken.getIssuedAt().after(new Date())) {
            throw new AuthenticationTokenValidationException(
                    Reason.INVALID,
                    new IllegalArgumentException("Token issued-at time is in the future")
            );
        }

        try {
            return new AuthenticatedIdentity(UUID.fromString(decodedToken.getSubject()));
        } catch (IllegalArgumentException exception) {
            throw new AuthenticationTokenValidationException(Reason.INVALID, exception);
        }
    }
}
