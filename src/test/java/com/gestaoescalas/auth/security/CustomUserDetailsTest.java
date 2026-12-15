package com.gestaoescalas.auth.security;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsTest {

    @Mock
    private Employee employee;

    private CustomUserDetails customUserDetails;

    @BeforeEach
    void setUp() {
        when(employee.getId()).thenReturn(1L);
        when(employee.getEmail()).thenReturn("employee@email.com");
        when(employee.getPassword()).thenReturn("encoded-password");
        when(employee.getRole()).thenReturn(Role.EMPLOYEE);
        when(employee.isActive()).thenReturn(true);

        customUserDetails = new CustomUserDetails(employee);
    }

    @Test
    void shouldMapEmployeeDataCorrectly() {
        assertEquals(1L, customUserDetails.getEmployeeId());
        assertEquals("employee@email.com", customUserDetails.getEmail());
        assertEquals("encoded-password", customUserDetails.getPassword());
        assertEquals("EMPLOYEE", customUserDetails.getRole());
        assertTrue(customUserDetails.isActive());
    }

    @Test
    void shouldReturnEmailAsUsername() {
        assertEquals(
                "employee@email.com",
                customUserDetails.getUsername()
        );
    }

    @Test
    void shouldReturnRoleAsGrantedAuthority() {
        assertEquals(
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")),
                customUserDetails.getAuthorities()
        );
    }

    @Test
    void shouldReturnEnabledWhenEmployeeIsActive() {
        assertTrue(customUserDetails.isEnabled());
    }

    @Test
    void shouldReturnDisabledWhenEmployeeIsInactive() {
        when(employee.isActive()).thenReturn(false);

        customUserDetails = new CustomUserDetails(employee);

        assertFalse(customUserDetails.isEnabled());
    }

    @Test
    void shouldReturnPasswordChangeAuthorityWhenPasswordChangeIsRequired() {
        when(employee.isMustChangePassword()).thenReturn(true);

        customUserDetails = new CustomUserDetails(employee);

        assertEquals(
                List.of(new SimpleGrantedAuthority("ROLE_PASSWORD_CHANGE_REQUIRED")),
                customUserDetails.getAuthorities()
        );
    }

    @Test
    void shouldMapMustChangePasswordCorrectly() {
        when(employee.isMustChangePassword()).thenReturn(true);

        customUserDetails = new CustomUserDetails(employee);

        assertTrue(customUserDetails.isMustChangePassword());
    }

    @Test
    void shouldReturnRoleAuthorityWhenPasswordChangeIsNotRequired() {
        when(employee.isMustChangePassword()).thenReturn(false);

        customUserDetails = new CustomUserDetails(employee);

        assertEquals(
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")),
                customUserDetails.getAuthorities()
        );
    }
}
