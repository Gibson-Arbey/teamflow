package co.api.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorsConfigTest {

    private CorsConfig corsConfig;

    @BeforeEach
    void setUp() {
        corsConfig = new CorsConfig();
    }

    @Test
    void configuresCorsForBearerAndApiVersionHeaders() {
        List<String> origins = List.of("http://example.com", "http://another.com");
        CorsConfigurationSource source = corsConfig.corsConfigurationSource(origins);
        CorsConfiguration retrievedConfig = source.getCorsConfiguration(
                new MockHttpServletRequest("OPTIONS", "/api/auth/login")
        );

        assertNotNull(source);
        assertNotNull(retrievedConfig);
        assertEquals(Boolean.TRUE, retrievedConfig.getAllowCredentials());
        assertEquals(origins, retrievedConfig.getAllowedOrigins());
        assertEquals(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"), retrievedConfig.getAllowedMethods());
        assertTrue(retrievedConfig.getAllowedHeaders().contains("Authorization"));
        assertTrue(retrievedConfig.getAllowedHeaders().contains("X-Api-Version"));
        assertEquals(List.of("WWW-Authenticate"), retrievedConfig.getExposedHeaders());
    }
}
