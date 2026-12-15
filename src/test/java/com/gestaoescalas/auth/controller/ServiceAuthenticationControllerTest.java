package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.ServiceTokenRequest;
import com.gestaoescalas.auth.exception.InvalidServiceCredentialsException;
import com.gestaoescalas.auth.service.ServiceAuthenticationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceAuthenticationControllerTest {

    @Mock
    private ServiceAuthenticationService serviceAuthenticationService;

    @InjectMocks
    private ServiceAuthenticationController controller;

    @Test
    void shouldGenerateTokenSuccessfully() {

        ServiceTokenRequest request =
                new ServiceTokenRequest("schedule-service", "secret");

        when(serviceAuthenticationService.authenticate(
                "schedule-service", "secret"))
                .thenReturn("generated-token");

        ResponseEntity<Map<String, String>> response =
                controller.generateToken(request);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(
                "generated-token",
                response.getBody().get("access_token")
        );
        assertEquals(1, response.getBody().size());

        verify(serviceAuthenticationService, times(1))
                .authenticate("schedule-service", "secret");

        verifyNoMoreInteractions(serviceAuthenticationService);
    }

    @Test
    void shouldPropagateInvalidServiceCredentialsException() {

        ServiceTokenRequest request =
                new ServiceTokenRequest("schedule-service", "wrong-secret");

        InvalidServiceCredentialsException exception =
                new InvalidServiceCredentialsException(
                        "Credenciais de serviço inválidas."
                );

        when(serviceAuthenticationService.authenticate(
                "schedule-service", "wrong-secret"))
                .thenThrow(exception);

        InvalidServiceCredentialsException thrown =
                assertThrows(
                        InvalidServiceCredentialsException.class,
                        () -> controller.generateToken(request)
                );

        assertSame(exception, thrown);

        verify(serviceAuthenticationService, times(1))
                .authenticate("schedule-service", "wrong-secret");

        verifyNoMoreInteractions(serviceAuthenticationService);
    }

    @Test
    void shouldPropagateUnexpectedServiceException() {

        ServiceTokenRequest request =
                new ServiceTokenRequest("schedule-service", "secret");

        RuntimeException exception =
                new RuntimeException("Erro interno na autenticação do serviço.");

        when(serviceAuthenticationService.authenticate(
                "schedule-service", "secret"))
                .thenThrow(exception);

        RuntimeException thrown =
                assertThrows(
                        RuntimeException.class,
                        () -> controller.generateToken(request)
                );

        assertSame(exception, thrown);

        verify(serviceAuthenticationService, times(1))
                .authenticate("schedule-service", "secret");

        verifyNoMoreInteractions(serviceAuthenticationService);
    }
}
