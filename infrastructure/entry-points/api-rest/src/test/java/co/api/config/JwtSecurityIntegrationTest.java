package co.api.config;

import co.api.authentication.AuthenticationApiRest;
import co.api.security.CorsConfig;
import co.api.security.SecurityConfig;
import co.model.authentication.AuthenticatedIdentity;
import co.model.authentication.Authentication;
import co.model.authentication.exception.AuthenticationTokenGenerationException;
import co.model.authentication.exception.AuthenticationTokenValidationException;
import co.model.authentication.exception.AuthenticationTokenValidationException.Reason;
import co.model.authentication.gateways.AuthenticationTokenValidator;
import co.model.user.gateways.UserRepository;
import co.usecase.authentication.LoginUseCase;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JwtSecurityIntegrationTest {

    private static final UUID USER_ID = UUID.fromString("2139d5d6-802c-4f65-9e33-e4699b9e17cf");
    private static AnnotationConfigWebApplicationContext context;
    private static MockMvc mockMvc;
    private static AuthenticationTokenValidator tokenValidator;
    private static UserRepository userRepository;
    private static LoginUseCase loginUseCase;

    @BeforeAll
    static void setUp() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.getEnvironment().getPropertySources().addFirst(new org.springframework.core.env.MapPropertySource(
                "securityIntegrationTest", java.util.Map.of("cors.allowed-origins", "http://localhost")
        ));
        context.register(TestConfiguration.class);
        context.refresh();
        tokenValidator = context.getBean(AuthenticationTokenValidator.class);
        userRepository = context.getBean(UserRepository.class);
        loginUseCase = context.getBean(LoginUseCase.class);
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean(FilterChainProxy.class))
                .build();
    }

    @AfterAll
    static void tearDown() {
        SecurityContextHolder.clearContext();
        context.close();
    }

    @BeforeEach
    void resetMocks() {
        reset(tokenValidator, userRepository, loginUseCase);
    }

    @Test
    void loginAndRegistrationRoutesArePublic() throws Exception {
        when(loginUseCase.execute(any())).thenReturn(new Authentication(
                USER_ID, "tester", "tester@example.com", "issued-token"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"tester@example.com\",\"password\":\"correct-password\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"token\":\"issued-token\",\"userId\":\"" + USER_ID
                        + "\",\"username\":\"tester\",\"email\":\"tester@example.com\"}"));

        mockMvc.perform(post("/api/user")).andExpect(status().isOk());
    }

    @Test
    void protectedRouteRejectsMissingAndInvalidTokensAndAcceptsValidToken() throws Exception {
        mockMvc.perform(get("/api/protected"))
                .andExpect(status().isUnauthorized());

        when(tokenValidator.validate("invalid-token")).thenThrow(
                new AuthenticationTokenValidationException(Reason.INVALID, new IllegalArgumentException("bad"))
        );
        mockMvc.perform(get("/api/protected").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        when(tokenValidator.validate("valid-token")).thenReturn(new AuthenticatedIdentity(USER_ID));
        when(userRepository.isActive(USER_ID)).thenReturn(true);
        mockMvc.perform(get("/api/protected").header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(content().string(USER_ID.toString()));
    }

    @Test
    void roomEventStreamRequiresTheSameBearerAuthentication() throws Exception {
        mockMvc.perform(get("/api/rooms/" + UUID.randomUUID() + "/events"))
                .andExpect(status().isUnauthorized());

        when(tokenValidator.validate("valid-token")).thenReturn(new AuthenticatedIdentity(USER_ID));
        when(userRepository.isActive(USER_ID)).thenReturn(true);

        mockMvc.perform(get("/api/rooms/" + UUID.randomUUID() + "/events")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(content().string("authorized"));
    }

    @Test
    void registersOnlyOneSecurityFilterChain() {
        assertEquals(1, context.getBeansOfType(SecurityFilterChain.class).size());
    }

    @Test
    void accessDeniedResponseDoesNotExposeAuthorizationDetails() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        AccessDeniedHandler handler = context.getBean(AccessDeniedHandler.class);

        handler.handle(new MockHttpServletRequest(), response, new AccessDeniedException("sensitive role details"));

        assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
        assertEquals("Forbidden", response.getErrorMessage());
    }

    @Test
    void tokenGenerationFailureReturnsGenericInternalError() throws Exception {
        when(loginUseCase.execute(any())).thenThrow(
                new AuthenticationTokenGenerationException(new IllegalStateException("private signing detail"))
        );

        var result = mockMvc.perform(post("/api/auth/login")
                        .contentType("application/json")
                        .content("{\"email\":\"tester@example.com\",\"password\":\"correct-password\"}"))
                .andExpect(status().isInternalServerError())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains("Unable to complete authentication"));
        assertFalse(responseBody.contains("private signing detail"));
    }

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, CorsConfig.class, ApiVersionConfig.class,
            AuthenticationApiRest.class, HandlerAdvice.class, TestController.class})
    static class TestConfiguration {

        @Bean
        AuthenticationTokenValidator authenticationTokenValidator() {
            return mock(AuthenticationTokenValidator.class);
        }

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        LoginUseCase loginUseCase() {
            return mock(LoginUseCase.class);
        }
    }

    @RestController
    static class TestController {

        @PostMapping(path = "/api/user", version = ApiPath.V1)
        int register() {
            return HttpServletResponse.SC_OK;
        }

        @GetMapping(path = "/api/protected", version = ApiPath.V1)
        String protectedRoute() {
            AuthenticatedIdentity identity = (AuthenticatedIdentity)
                    SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            return identity.userId().toString();
        }

        @GetMapping(path = "/api/rooms/{roomId}/events", version = ApiPath.V1)
        String roomEvents() {
            return "authorized";
        }
    }
}
