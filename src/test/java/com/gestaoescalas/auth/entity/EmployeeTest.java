package com.gestaoescalas.auth.entity;

import com.gestaoescalas.auth.enums.Role;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {

    @Test
    void shouldCreateEmployeeWithMustChangePasswordFalse() {

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        assertEquals("Gustavo", employee.getName());
        assertEquals("gustavo@email.com", employee.getEmail());
        assertEquals("encoded-password", employee.getPassword());
        assertEquals(Role.EMPLOYEE, employee.getRole());
        assertTrue(employee.isActive());
        assertFalse(employee.isMustChangePassword());
    }

    @Test
    void shouldRequirePasswordChange() {

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "temporary-password",
                Role.EMPLOYEE,
                true
        );

        employee.requirePasswordChange();

        assertTrue(employee.isMustChangePassword());
    }

    @Test
    void shouldCompletePasswordChange() {

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "temporary-password",
                Role.ADMIN,
                true
        );

        employee.requirePasswordChange();

        employee.completePasswordChange("new-encoded-password");

        assertEquals("new-encoded-password", employee.getPassword());
        assertFalse(employee.isMustChangePassword());
    }

    @Test
    void shouldInitializeTimestampsOnCreate() {

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        employee.onCreate();

        assertNotNull(employee.getCreatedAt());
        assertNotNull(employee.getUpdatedAt());
        assertEquals(employee.getCreatedAt(), employee.getUpdatedAt());
    }

    @Test
    void shouldUpdateUpdatedAtOnUpdate() throws InterruptedException {

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        employee.onCreate();

        LocalDateTime previousUpdatedAt = employee.getUpdatedAt();

        Thread.sleep(2);

        employee.onUpdate();

        assertTrue(employee.getUpdatedAt().isAfter(previousUpdatedAt));
    }
}

