package co.api.security.filter;

import co.model.authentication.AuthenticatedIdentity;
import co.model.authentication.exception.AuthenticationTokenValidationException;
import co.model.authentication.exception.AuthenticationTokenValidationException.Reason;
import co.model.authentication.gateways.AuthenticationTokenValidator;
import co.model.user.gateways.UserRepository;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private final AuthenticationTokenValidator tokenValidator = mock(AuthenticationTokenValidator.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AuthenticationEntryPoint authenticationEntryPoint = mock(AuthenticationEntryPoint.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
            tokenValidator, userRepository, authenticationEntryPoint
    );

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void allowsRequestsWithoutTokenToContinueToAuthorizationRules() throws ServletException, IOException {
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), chain);

        assertNotNull(chain.getRequest());
        verify(tokenValidator, never()).validate("token");
        verify(authenticationEntryPoint, never()).commence(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void setsAuthenticatedIdentityForValidBearerToken() throws ServletException, IOException {
        UUID userId = UUID.randomUUID();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer signed-token");
        MockFilterChain chain = new MockFilterChain();
        when(tokenValidator.validate("signed-token")).thenReturn(new AuthenticatedIdentity(userId));
        when(userRepository.isActive(userId)).thenReturn(true);

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertEquals(new AuthenticatedIdentity(userId), authentication.getPrincipal());
        assertEquals(0, authentication.getAuthorities().size());
        assertNotNull(chain.getRequest());
    }

    @Test
    void rejectsInvalidBearerTokenWithoutCallingTheDownstreamChain() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(tokenValidator.validate("invalid-token")).thenThrow(
                new AuthenticationTokenValidationException(Reason.INVALID, new IllegalArgumentException("bad token"))
        );

        filter.doFilter(request, response, new MockFilterChain());

        verify(authenticationEntryPoint).commence(org.mockito.ArgumentMatchers.eq(request),
                org.mockito.ArgumentMatchers.eq(response), org.mockito.ArgumentMatchers.any());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void rejectsNonBearerAuthorizationHeader() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic credentials");

        filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        verify(tokenValidator, never()).validate("credentials");
        verify(authenticationEntryPoint).commence(
                org.mockito.ArgumentMatchers.eq(request),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        );
    }
}
