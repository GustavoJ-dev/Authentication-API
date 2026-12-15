package com.gestaoescalas.auth.dto;

import com.gestaoescalas.auth.enums.Role;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeResponseDTOTest {

    @Test
    void shouldCreateEmployeeResponseWithAllFields() {

        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = createdAt.plusMinutes(10);

        EmployeeResponseDTO dto = new EmployeeResponseDTO(
                1L,
                "Employee",
                "employee@email.com",
                Role.EMPLOYEE,
                true,
                createdAt,
                updatedAt
        );

        assertEquals(1L, dto.id());
        assertEquals("Employee", dto.name());
        assertEquals("employee@email.com", dto.email());
        assertEquals(Role.EMPLOYEE, dto.role());
        assertTrue(dto.active());
        assertEquals(createdAt, dto.createdAt());
        assertEquals(updatedAt, dto.updatedAt());
    }

    @Test
    void shouldRepresentInactiveEmployee() {

        EmployeeResponseDTO dto = new EmployeeResponseDTO(
                2L,
                "Inactive Employee",
                "inactive@email.com",
                Role.EMPLOYEE,
                false,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        assertFalse(dto.active());
    }
}

