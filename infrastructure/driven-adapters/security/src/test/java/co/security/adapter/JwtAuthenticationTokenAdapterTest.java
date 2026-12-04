package co.security.adapter;

import co.model.authentication.AuthenticatedIdentity;
import co.model.authentication.exception.AuthenticationTokenValidationException;
import co.model.authentication.exception.AuthenticationTokenValidationException.Reason;
import co.security.config.JwtProperties;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtAuthenticationTokenAdapterTest {

    private static final String ISSUER = "teamflow-test";
    private static final byte[] SECRET = "0123456789abcdef0123456789abcdef".getBytes(StandardCharsets.UTF_8);
    private static final String SECRET_BASE64 = Base64.getEncoder().encodeToString(SECRET);

    private JwtAuthenticationTokenAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JwtAuthenticationTokenAdapter(new JwtProperties(ISSUER, SECRET_BASE64, Duration.ofMinutes(5)));
    }

    @Test
    void generatesAndValidatesTokenWithOnlyUserIdentityClaims() {
        UUID userId = UUID.randomUUID();

        String token = adapter.generateToken(userId);
        var decoded = JWT.decode(token);

        assertEquals(userId.toString(), decoded.getSubject());
        assertEquals(ISSUER, decoded.getIssuer());
        assertNotNull(decoded.getIssuedAt());
        assertNotNull(decoded.getExpiresAt());
        assertFalse(decoded.getId().isBlank());
        assertNull(decoded.getClaim("role").asString());
        assertNull(decoded.getClaim("email").asString());
        assertEquals(new AuthenticatedIdentity(userId), adapter.validate(token));
    }

    @Test
    void rejectsTamperedTokenAsInvalid() {
        String token = adapter.generateToken(UUID.randomUUID());

        AuthenticationTokenValidationException exception = assertThrows(
                AuthenticationTokenValidationException.class,
                () -> adapter.validate(token + "tampered")
        );

        assertEquals(Reason.INVALID, exception.getReason());
        assertNotNull(exception.getCause());
    }

    @Test
    void distinguishesExpiredToken() {
        Instant now = Instant.now();
        String expiredToken = JWT.create()
                .withIssuer(ISSUER)
                .withSubject(UUID.randomUUID().toString())
                .withIssuedAt(Date.from(now.minusSeconds(120)))
                .withExpiresAt(Date.from(now.minusSeconds(60)))
                .sign(Algorithm.HMAC256(SECRET));

        AuthenticationTokenValidationException exception = assertThrows(
                AuthenticationTokenValidationException.class,
                () -> adapter.validate(expiredToken)
        );

        assertEquals(Reason.EXPIRED, exception.getReason());
        assertNotNull(exception.getCause());
    }

    @Test
    void rejectsSignedTokensMissingRequiredClaims() {
        String token = JWT.create()
                .withIssuer(ISSUER)
                .withExpiresAt(Date.from(Instant.now().plusSeconds(60)))
                .sign(Algorithm.HMAC256(SECRET));

        AuthenticationTokenValidationException exception = assertThrows(
                AuthenticationTokenValidationException.class,
                () -> adapter.validate(token)
        );

        assertEquals(Reason.INVALID, exception.getReason());
    }

    @Test
    void refusesWeakSigningKeysAtStartup() {
        String weakSecret = Base64.getEncoder().encodeToString("too-short".getBytes(StandardCharsets.UTF_8));

        assertThrows(
                IllegalStateException.class,
                () -> new JwtAuthenticationTokenAdapter(new JwtProperties(ISSUER, weakSecret, Duration.ofMinutes(5)))
        );
    }
}
