package com.gestaoescalas.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginResponseDTOTest {

    @Test
    void shouldCreateLoginResponse() {

        LoginResponseDTO dto = new LoginResponseDTO(
                "jwt-access-token",
                "Bearer",
                3600,
                false,
                "jwt-refresh-token",
                43200
        );

        assertEquals("jwt-access-token", dto.accessToken());
        assertEquals("Bearer", dto.tokenType());
        assertEquals(3600, dto.expiresIn());
        assertFalse(dto.mustChangePassword());
        assertEquals("jwt-refresh-token", dto.refreshToken());
        assertEquals(43200, dto.refreshTokenExpiresIn());
    }

    @Test
    void shouldIndicateMandatoryPasswordChange() {

        LoginResponseDTO dto = new LoginResponseDTO(
                "jwt-access-token",
                "Bearer",
                3600,
                true,
                null,
                0
        );

        assertTrue(dto.mustChangePassword());
        assertNull(dto.refreshToken());
        assertEquals(0, dto.refreshTokenExpiresIn());
    }
}