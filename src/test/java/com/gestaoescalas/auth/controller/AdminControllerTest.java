package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.EmployeeRequestDTO;
import com.gestaoescalas.auth.dto.EmployeeResponseDTO;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.exception.EmailAlreadyExistsException;
import com.gestaoescalas.auth.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private AdminController adminController;

    @Test
    void shouldRegisterAdminSuccessfully() {

        EmployeeRequestDTO request =
                new EmployeeRequestDTO(
                        "Admin",
                        "admin@email.com",
                        "SenhaSegura123"
                );

        LocalDateTime now = LocalDateTime.now();

        EmployeeResponseDTO expectedResponse =
                new EmployeeResponseDTO(
                        1L,
                        "Admin",
                        "admin@email.com",
                        Role.ADMIN,
                        true,
                        now,
                        now
                );

        when(employeeService.registerAdmin(request))
                .thenReturn(expectedResponse);

        ResponseEntity<EmployeeResponseDTO> response =
                adminController.registerAdmin(request);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(expectedResponse, response.getBody());

        verify(employeeService, times(1)).registerAdmin(request);
        verifyNoMoreInteractions(employeeService);
    }

    @Test
    void shouldPropagateEmailAlreadyExistsException() {

        EmployeeRequestDTO request =
                new EmployeeRequestDTO(
                        "Admin",
                        "admin@email.com",
                        "SenhaSegura123"
                );

        EmailAlreadyExistsException exception =
                new EmailAlreadyExistsException("admin@email.com");

        when(employeeService.registerAdmin(request))
                .thenThrow(exception);

        EmailAlreadyExistsException thrown =
                assertThrows(
                        EmailAlreadyExistsException.class,
                        () -> adminController.registerAdmin(request)
                );

        assertSame(exception, thrown);
        assertTrue(thrown.getMessage().contains("admin@email.com"));

        verify(employeeService, times(1)).registerAdmin(request);
        verifyNoMoreInteractions(employeeService);
    }

    @Test
    void shouldPropagateUnexpectedServiceException() {

        EmployeeRequestDTO request =
                new EmployeeRequestDTO(
                        "Admin",
                        "admin@email.com",
                        "SenhaSegura123"
                );

        RuntimeException exception =
                new RuntimeException("Erro interno ao cadastrar administrador.");

        when(employeeService.registerAdmin(request))
                .thenThrow(exception);

        RuntimeException thrown =
                assertThrows(
                        RuntimeException.class,
                        () -> adminController.registerAdmin(request)
                );

        assertSame(exception, thrown);

        verify(employeeService, times(1)).registerAdmin(request);
        verifyNoMoreInteractions(employeeService);
    }
}
