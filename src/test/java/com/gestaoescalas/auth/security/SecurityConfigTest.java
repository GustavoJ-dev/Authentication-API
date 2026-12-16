package com.gestaoescalas.auth.security;

import com.gestaoescalas.auth.config.TestContainersConfiguration;
import com.gestaoescalas.auth.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestContainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    private static final Path PRIVATE_KEY_PATH;
    private static final Path PUBLIC_KEY_PATH;

    static {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);

            KeyPair keyPair = generator.generateKeyPair();

            Path directory = Files.createTempDirectory("shiftflow-test-keys");

            PRIVATE_KEY_PATH = directory.resolve("private.pem");
            PUBLIC_KEY_PATH = directory.resolve("public.pem");

            String privateKey = """
                    -----BEGIN PRIVATE KEY-----
                    %s
                    -----END PRIVATE KEY-----
                    """.formatted(
                    Base64.getMimeEncoder(64, new byte[]{'\n'})
                            .encodeToString(keyPair.getPrivate().getEncoded())
            );

            String publicKey = """
                    -----BEGIN PUBLIC KEY-----
                    %s
                    -----END PUBLIC KEY-----
                    """.formatted(
                    Base64.getMimeEncoder(64, new byte[]{'\n'})
                            .encodeToString(keyPair.getPublic().getEncoded())
            );

            Files.writeString(PRIVATE_KEY_PATH, privateKey);
            Files.writeString(PUBLIC_KEY_PATH, publicKey);

        } catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("app.jwt.private-key", PRIVATE_KEY_PATH::toString);
        registry.add("app.jwt.public-key", PUBLIC_KEY_PATH::toString);

        registry.add("initial-admin.name", () -> "Admin Test");
        registry.add("initial-admin.email", () -> "admin@test.com");
        registry.add("initial-admin.password", () -> "test-password");
        registry.add("app.security.service-client-id", () -> "schedule-service-test");
        registry.add("app.security.service-client-secret", () -> "test-secret");
    }

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @Test
    void contextLoads() {
        assertNotNull(securityConfig);
    }

    @Test
    void shouldGrantOnlyPasswordChangeAuthorityWhenRequired() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("1")
                .claim("role", "ADMIN")
                .claim("must_change_password", true)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_PASSWORD_CHANGE_REQUIRED"));
        assertFalse(authorities.contains("ROLE_ADMIN"));
    }

    @Test
    void shouldGrantRoleAuthorityWhenPasswordChangeIsNotRequired() {
        Jwt jwt = Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("1")
                .claim("role", "ADMIN")
                .claim("must_change_password", false)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_ADMIN"));
    }


    @Test
    void shouldGrantAdminAuthority() {
        Jwt jwt = createJwt("ADMIN", false);

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_ADMIN"));
        assertFalse(authorities.contains("ROLE_EMPLOYEE"));
        assertFalse(authorities.contains("ROLE_PASSWORD_CHANGE_REQUIRED"));
        assertFalse(authorities.contains("ROLE_SCHEDULE_SERVICE"));
    }

    @Test
    void shouldGrantEmployeeAuthority() {
        Jwt jwt = createJwt("EMPLOYEE", false);

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_EMPLOYEE"));
        assertFalse(authorities.contains("ROLE_ADMIN"));
        assertFalse(authorities.contains("ROLE_PASSWORD_CHANGE_REQUIRED"));
        assertFalse(authorities.contains("ROLE_SCHEDULE_SERVICE"));
    }

    @Test
    void shouldGrantScheduleServiceAuthorityWhenClientIdIsValid() {
        Jwt jwt = Jwt.withTokenValue("service-token")
                .header("alg", "RS256")
                .subject("schedule-service")
                .claim("token_type", "service")
                .claim("client_id", "schedule-service-test")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_SCHEDULE_SERVICE"));
        assertFalse(authorities.contains("ROLE_ADMIN"));
        assertFalse(authorities.contains("ROLE_EMPLOYEE"));
        assertFalse(authorities.contains("ROLE_PASSWORD_CHANGE_REQUIRED"));
    }

    @Test
    void shouldNotGrantScheduleServiceAuthorityWhenClientIdIsInvalid() {
        Jwt jwt = Jwt.withTokenValue("service-token")
                .header("alg", "RS256")
                .subject("schedule-service")
                .claim("token_type", "service")
                .claim("client_id", "invalid-client")
                .claim("role", "EMPLOYEE")
                .claim("must_change_password", false)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();

        var authentication = jwtAuthenticationConverter.convert(jwt);

        assertNotNull(authentication);

        var authorities = authentication.getAuthorities()
                .stream()
                .map(authority -> authority.getAuthority())
                .toList();

        assertTrue(authorities.contains("ROLE_EMPLOYEE"));
        assertFalse(authorities.contains("ROLE_ADMIN"));
        assertFalse(authorities.contains("ROLE_PASSWORD_CHANGE_REQUIRED"));
        assertFalse(authorities.contains("ROLE_SCHEDULE_SERVICE"));
    }

    @Test
    void shouldAllowUnauthenticatedAccessToLogin() throws Exception {

        mockMvc.perform(post("/auth-service/v1/auth/login")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAllowUnauthenticatedAccessToRefresh() throws Exception {

        mockMvc.perform(post("/auth-service/v1/auth/refresh")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldDenyUnauthenticatedAccessToEmployeeRegistration() throws Exception {

        mockMvc.perform(post("/auth-service/v1/auth/register")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = "ROLE_EMPLOYEE")
    void shouldDenyEmployeeAccessToEmployeeRegistration() throws Exception {

        mockMvc.perform(post("/auth-service/v1/auth/register")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_EMPLOYEE")
    void shouldDenyEmployeeAccessToInternalEndpoint() throws Exception {

        mockMvc.perform(get("/auth-service/v1/internal/employees/1/status"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_SCHEDULE_SERVICE")
    void shouldAllowScheduleServiceAccessToInternalEndpoint() throws Exception {

        when(employeeService.isEmployeeActive(1L)).thenReturn(true);

        mockMvc.perform(get("/auth-service/v1/internal/employees/1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @WithMockUser(authorities = "ROLE_EMPLOYEE")
    void shouldDenyEmployeeAccessToAdminRegistration() throws Exception {

        mockMvc.perform(post("/auth-service/v1/admins")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_ADMIN")
    void shouldAllowAdminAccessToAdminRegistration() throws Exception {

        mockMvc.perform(post("/auth-service/v1/admins")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ROLE_EMPLOYEE")
    void shouldDenyEmployeeAccessToPasswordChange() throws Exception {

        mockMvc.perform(post("/auth-service/v1/auth/change-password")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(
            authorities = "ROLE_PASSWORD_CHANGE_REQUIRED",
            username = "1"
    )
    void shouldAllowPasswordChangeRequiredUserAccess() throws Exception {

        mockMvc.perform(post("/auth-service/v1/auth/change-password")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    private Jwt createJwt(String role, boolean mustChangePassword) {
        return Jwt.withTokenValue("test-token")
                .header("alg", "RS256")
                .subject("1")
                .claim("role", role)
                .claim("must_change_password", mustChangePassword)
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(900))
                .build();
    }

}
