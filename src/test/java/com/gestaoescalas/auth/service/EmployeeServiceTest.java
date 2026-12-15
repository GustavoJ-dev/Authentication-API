package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.dto.EmployeeRequestDTO;
import com.gestaoescalas.auth.dto.EmployeeResponseDTO;
import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.exception.EmailAlreadyExistsException;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void shouldReturnTrueWhenEmployeeIsActive(){

        when(employeeRepository.existsByIdAndActiveTrue(1L)).thenReturn(true);

        boolean result = employeeService.isEmployeeActive(1L);

        assertTrue(result);

        verify(employeeRepository).existsByIdAndActiveTrue(1L);
    }

    @Test
    void shouldReturnFalseWhenEmployeeIsNotActive(){

        when(employeeRepository.existsByIdAndActiveTrue(2L)).thenReturn(false);

        boolean result = employeeService.isEmployeeActive(2L);

        assertFalse(result);

        verify(employeeRepository).existsByIdAndActiveTrue(2L);
    }

    @Test
    void shouldRegisterEmployeeSuccessfully(){

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                " Gustavo Silva ",
                " GUSTAVO@GMAIL.COM ",
                "12345678"
        );

        Employee savedEmployee = new Employee(
                "Gustavo Silva",
                "gustavo@gmail.com",
                "encodedPassword",
                Role.EMPLOYEE,
                true
        );

        when(employeeRepository.existsByEmailIgnoreCase("gustavo@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encodedPassword");
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        EmployeeResponseDTO response = employeeService.register(request);

        assertEquals("gustavo@gmail.com", response.email());

        verify(employeeRepository).save(any(Employee.class));
        verify(passwordEncoder).encode("12345678");
        verify(employeeRepository).existsByEmailIgnoreCase("gustavo@gmail.com");

    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists(){


        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "Gustavo Silva",
                "gustavo@email.com",
                "12345678"
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email()))
                .thenReturn(true);


        assertThrows(EmailAlreadyExistsException.class,
                () -> employeeService.register(request));

        verify(employeeRepository).existsByEmailIgnoreCase("gustavo@email.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void shouldNormalizeNameAndEmailWhenRegistering() {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                " Gustavo Silva ",
                " GUSTAVO@EMAIL.COM ",
                "12345678"
        );

        when(employeeRepository.existsByEmailIgnoreCase("gustavo@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("12345678"))
                .thenReturn("encodedPassword");

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponseDTO response = employeeService.register(request);

        assertEquals("Gustavo Silva", response.name());
        assertEquals("gustavo@email.com", response.email());
    }

    @Test
    void shouldSaveEmployeeWithEncodedPassword() {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "Gustavo Silva",
                "gustavo@email.com",
                "12345678"
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("encodedPassword");

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        employeeService.register(request);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);

        verify(employeeRepository).save(captor.capture());

        Employee employeeSaved = captor.getValue();

        assertEquals("encodedPassword", employeeSaved.getPassword());
    }

    @Test
    void shouldRegisterEmployeeWithDefaultRoleAndActiveStatus() {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "Gustavo Silva",
                "gustavo@email.com",
                "12345678"
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email()))
                .thenReturn(false);

        when(passwordEncoder.encode(request.password()))
                .thenReturn("encodedPassword");

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        employeeService.register(request);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);

        verify(employeeRepository).save(captor.capture());

        Employee employeeSaved = captor.getValue();

        assertEquals(Role.EMPLOYEE, employeeSaved.getRole());
        assertTrue(employeeSaved.isActive());
    }

    @Test
    void shouldNotEncodePasswordWhenEmailAlreadyExists() {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "Gustavo Silva",
                "gustavo@email.com",
                "12345678"
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email()))
                .thenReturn(true);

        assertThrows(
                EmailAlreadyExistsException.class,
                () -> employeeService.register(request)
        );

        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldMapSavedEmployeeToResponseDTO() {

        EmployeeRequestDTO request = new EmployeeRequestDTO(
                " Gustavo Silva ",
                " GUSTAVO@EMAIL.COM ",
                "12345678"
        );

        Employee savedEmployee = new Employee(
                "Gustavo Silva",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        savedEmployee.setId(10L);
        LocalDateTime now = LocalDateTime.now();

        savedEmployee.setCreatedAt(now);
        savedEmployee.setUpdatedAt(now);

        when(employeeRepository.existsByEmailIgnoreCase("gustavo@email.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("12345678"))
                .thenReturn("encoded-password");

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(savedEmployee);

        EmployeeResponseDTO response = employeeService.register(request);

        assertEquals(10L, response.id());
        assertEquals("Gustavo Silva", response.name());
        assertEquals("gustavo@email.com", response.email());
        assertEquals(Role.EMPLOYEE, response.role());
        assertTrue(response.active());
        assertEquals(now, response.createdAt());
        assertEquals(now, response.updatedAt());
    }
}
