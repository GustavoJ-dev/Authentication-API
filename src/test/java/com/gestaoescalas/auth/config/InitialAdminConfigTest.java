package com.gestaoescalas.auth.config;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InitialAdminConfigTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private InitialAdminConfig initialAdminConfig;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(initialAdminConfig, "name", " Admin ");
        ReflectionTestUtils.setField(initialAdminConfig, "email", " ADMIN@EMAIL.COM ");
        ReflectionTestUtils.setField(initialAdminConfig, "password", "initial-password");
    }

    @Test
    void shouldCreateInitialAdminWhenDoesNotExist() throws Exception {

        when(employeeRepository.existsByEmailIgnoreCase("admin@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("initial-password"))
                .thenReturn("encoded-password");

        CommandLineRunner runner = initialAdminConfig.createInitialAdmin();

        runner.run();

        ArgumentCaptor<Employee> employeeCaptor =
                ArgumentCaptor.forClass(Employee.class);

        verify(employeeRepository).save(employeeCaptor.capture());

        Employee savedEmployee = employeeCaptor.getValue();

        assertEquals("Admin", savedEmployee.getName());
        assertEquals("admin@email.com", savedEmployee.getEmail());
        assertEquals("encoded-password", savedEmployee.getPassword());
        assertEquals(Role.ADMIN, savedEmployee.getRole());
        assertTrue(savedEmployee.isActive());
        assertTrue(savedEmployee.isMustChangePassword());

        verify(employeeRepository)
                .existsByEmailIgnoreCase("admin@email.com");

        verify(passwordEncoder).encode("initial-password");
    }

    @Test
    void shouldNotCreateAdminWhenEmailAlreadyExists() throws Exception {

        when(employeeRepository.existsByEmailIgnoreCase("admin@email.com"))
                .thenReturn(true);

        CommandLineRunner runner = initialAdminConfig.createInitialAdmin();

        runner.run();

        verify(employeeRepository)
                .existsByEmailIgnoreCase("admin@email.com");

        verify(employeeRepository, never())
                .save(any(Employee.class));

        verify(passwordEncoder, never())
                .encode(anyString());
    }

    @Test
    void shouldNormalizeConfiguredEmailBeforeCheckingExistence() throws Exception {

        when(employeeRepository.existsByEmailIgnoreCase("admin@email.com"))
                .thenReturn(true);

        CommandLineRunner runner = initialAdminConfig.createInitialAdmin();

        runner.run();

        verify(employeeRepository)
                .existsByEmailIgnoreCase("admin@email.com");

        verifyNoMoreInteractions(employeeRepository);
        verifyNoInteractions(passwordEncoder);
    }
}
