package co.config;

import co.filestorage.adapter.FileStorageAdapter;
import co.filestorage.adapter.UserImageStorageAdapter;
import co.filestorage.config.FileStorageProperties;
import co.model.authentication.gateways.AuthenticationTokenRepository;
import co.model.authentication.gateways.AuthenticationTokenValidator;
import co.model.community.gateways.CommunityRepository;
import co.model.membership.gateways.MembershipRepository;
import co.model.room.gateways.RoomMembershipRepository;
import co.model.room.gateways.RoomRepository;
import co.model.shared.gateways.FileResourceRepository;
import co.model.user.gateways.PasswordEncoderRepository;
import co.model.user.gateways.UserImageRepository;
import co.model.user.gateways.UserRepository;
import co.security.adapter.BCryptPasswordEncoderAdapter;
import co.security.adapter.JwtAuthenticationTokenAdapter;
import co.security.config.JwtProperties;
import co.security.config.PasswordEncoderConfiguration;
import co.usecase.authentication.LoginUseCase;
import co.usecase.user.RegisterUserUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class FileStorageWiringTest {

    @Test
    void resolvesUserImageAndGenericStorageBeansForRegisterUseCase() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("adapterWiringTest", Map.of(
                    "app.storage.paths.users", "storage/users",
                    "security.jwt.issuer", "teamflow-test",
                    "security.jwt.secret-base64", "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
                    "security.jwt.access-token-ttl", "PT5M"
            )));
            context.register(TestConfiguration.class);
            context.refresh();

            assertNotNull(context.getBean(RegisterUserUseCase.class));
            assertNotNull(context.getBean(LoginUseCase.class));
            assertNotNull(context.getBean(UserImageRepository.class));
            assertNotNull(context.getBean(FileResourceRepository.class));
            assertNotNull(context.getBean(PasswordEncoderRepository.class));
            assertNotNull(context.getBean(AuthenticationTokenRepository.class));
            assertNotNull(context.getBean(AuthenticationTokenValidator.class));
            assertEquals(Path.of("storage/users"), context.getBean(FileStorageProperties.class).paths().get("users"));
        }
    }

    @Configuration
    @ConfigurationPropertiesScan(basePackageClasses = {FileStorageProperties.class, JwtProperties.class})
    @Import({UseCasesConfig.class, FileStorageAdapter.class, UserImageStorageAdapter.class,
            JwtAuthenticationTokenAdapter.class, BCryptPasswordEncoderAdapter.class, PasswordEncoderConfiguration.class})
    static class TestConfiguration {

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        CommunityRepository communityRepository() {
            return mock(CommunityRepository.class);
        }

        @Bean
        MembershipRepository membershipRepository() {
            return mock(MembershipRepository.class);
        }

        @Bean
        RoomRepository roomRepository() {
            return mock(RoomRepository.class);
        }

        @Bean
        RoomMembershipRepository roomMembershipRepository() {
            return mock(RoomMembershipRepository.class);
        }

    }
}
