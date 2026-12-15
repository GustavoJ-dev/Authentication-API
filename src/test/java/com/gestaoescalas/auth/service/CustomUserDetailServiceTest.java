package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import com.gestaoescalas.auth.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private CustomUserDetailService customUserDetailService;

    @Test
    void shouldLoadUserAndMapEmployeeDetails() {

        Employee employee = mock(Employee.class);

        when(employee.getId()).thenReturn(15L);
        when(employee.getEmail()).thenReturn("gustavo@email.com");
        when(employee.getPassword()).thenReturn("encoded-password");
        when(employee.getRole()).thenReturn(Role.EMPLOYEE);
        when(employee.isActive()).thenReturn(true);
        when(employee.isMustChangePassword()).thenReturn(false);

        when(employeeRepository.findByEmailIgnoreCase("gustavo@email.com"))
                .thenReturn(Optional.of(employee));

        UserDetails result =
                customUserDetailService.loadUserByUsername("gustavo@email.com");

        assertInstanceOf(CustomUserDetails.class, result);

        CustomUserDetails userDetails = (CustomUserDetails) result;

        assertEquals(15L, userDetails.getEmployeeId());
        assertEquals("gustavo@email.com", userDetails.getEmail());
        assertEquals("gustavo@email.com", userDetails.getUsername());
        assertEquals("encoded-password", userDetails.getPassword());
        assertEquals("EMPLOYEE", userDetails.getRole());
        assertTrue(userDetails.isEnabled());
        assertFalse(userDetails.isMustChangePassword());

        assertEquals(
                java.util.List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")),
                userDetails.getAuthorities()
        );

        verify(employeeRepository)
                .findByEmailIgnoreCase("gustavo@email.com");
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotExist() {

        when(employeeRepository.findByEmailIgnoreCase("inexistente@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailService.loadUserByUsername(
                        "inexistente@email.com"
                )
        );

        verify(employeeRepository)
                .findByEmailIgnoreCase("inexistente@email.com");
    }

    @Test
    void shouldLoadInactiveEmployeeWithoutEnablingAccount() {

        Employee employee = mock(Employee.class);

        when(employee.getId()).thenReturn(20L);
        when(employee.getEmail()).thenReturn("inactive@email.com");
        when(employee.getPassword()).thenReturn("encoded-password");
        when(employee.getRole()).thenReturn(Role.EMPLOYEE);
        when(employee.isActive()).thenReturn(false);
        when(employee.isMustChangePassword()).thenReturn(false);

        when(employeeRepository.findByEmailIgnoreCase("inactive@email.com"))
                .thenReturn(Optional.of(employee));

        UserDetails result =
                customUserDetailService.loadUserByUsername("inactive@email.com");

        assertNotNull(result);
        assertFalse(result.isEnabled());
    }
}
