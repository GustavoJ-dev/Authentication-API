package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.ServiceClientProperties;
import com.gestaoescalas.auth.exception.InvalidServiceCredentialsException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceAuthenticationServiceTest {

    @Mock
    private ServiceClientProperties serviceClientProperties;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private ServiceAuthenticationService service;

    @Test
    void shouldAuthenticateServiceWithValidCredentials() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        when(serviceClientProperties.serviceClientSecret())
                .thenReturn("secret");

        when(jwtService.generateServiceToken())
                .thenReturn("generated-token");

        String token = service.authenticate("schedule-service", "secret");

        assertEquals("generated-token", token);

        verify(jwtService).generateServiceToken();
    }

    @Test
    void shouldThrowExceptionWhenClientIdIsInvalid() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        assertThrows(
                InvalidServiceCredentialsException.class,
                () -> service.authenticate("invalid-client", "secret")
        );

        verify(jwtService, never()).generateServiceToken();
    }

    @Test
    void shouldThrowExceptionWhenClientSecretIsInvalid() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        when(serviceClientProperties.serviceClientSecret())
                .thenReturn("correct-secret");

        assertThrows(
                InvalidServiceCredentialsException.class,
                () -> service.authenticate("schedule-service", "wrong-secret")
        );

        verify(jwtService, never()).generateServiceToken();
    }

    @Test
    void shouldNotReadClientSecretWhenClientIdIsInvalid() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        assertThrows(
                InvalidServiceCredentialsException.class,
                () -> service.authenticate("invalid-client", "secret")
        );

        verify(serviceClientProperties, never()).serviceClientSecret();
        verifyNoInteractions(jwtService);
    }

    @Test
    void shouldThrowExceptionWhenClientIdHasDifferentCase() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        assertThrows(
                InvalidServiceCredentialsException.class,
                () -> service.authenticate("SCHEDULE-SERVICE", "secret")
        );

        verify(jwtService, never()).generateServiceToken();
    }

    @Test
    void shouldThrowExceptionWhenClientSecretIsEmpty() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        when(serviceClientProperties.serviceClientSecret())
                .thenReturn("correct-secret");

        assertThrows(
                InvalidServiceCredentialsException.class,
                () -> service.authenticate("schedule-service", "")
        );

        verify(jwtService, never()).generateServiceToken();
    }

    @Test
    void shouldThrowExceptionWhenClientSecretHasDifferentCase() {

        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        when(serviceClientProperties.serviceClientSecret())
                .thenReturn("Correct-Secret");

        assertThrows(
                InvalidServiceCredentialsException.class,
                () -> service.authenticate("schedule-service", "correct-secret")
        );

        verify(jwtService, never()).generateServiceToken();
    }
}