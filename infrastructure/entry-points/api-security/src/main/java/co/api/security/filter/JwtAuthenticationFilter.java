package co.api.security.filter;

import co.model.authentication.AuthenticatedIdentity;
import co.model.authentication.exception.AuthenticationTokenValidationException;
import co.model.authentication.gateways.AuthenticationTokenValidator;
import co.model.user.gateways.UserRepository;
import co.model.user.exception.UserStatusLookupException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = Logger.getLogger(JwtAuthenticationFilter.class.getName());

    private final AuthenticationTokenValidator tokenValidator;
    private final UserRepository userRepository;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null) {
            filterChain.doFilter(request, response);
            return;
        }

        String[] authorizationParts = authorization.trim().split("\\s+", 2);
        if (authorizationParts.length != 2 || !"Bearer".equalsIgnoreCase(authorizationParts[0])
                || authorizationParts[1].isBlank()) {
            reject(request, response, null);
            return;
        }

        try {
            AuthenticatedIdentity identity = tokenValidator.validate(authorizationParts[1]);
            if (!userRepository.isActive(identity.userId())) {
                reject(request, response, null);
                return;
            }
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    identity,
                    null,
                    List.of()
            );
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
        } catch (AuthenticationTokenValidationException exception) {
            reject(request, response, exception);
            return;
        } catch (UserStatusLookupException exception) {
            SecurityContextHolder.clearContext();
            LOGGER.log(Level.SEVERE, "Could not check the authenticated user's account status", exception);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Authentication temporarily unavailable");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void reject(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationTokenValidationException cause
    ) throws IOException, ServletException {
        SecurityContextHolder.clearContext();
        BadCredentialsException exception = new BadCredentialsException("Invalid bearer token", cause);
        authenticationEntryPoint.commence(request, response, exception);
    }
}
