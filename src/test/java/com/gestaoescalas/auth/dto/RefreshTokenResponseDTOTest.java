package com.gestaoescalas.auth.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenResponseDTOTest {

    @Test
    void shouldCreateRefreshTokenResponse() {

        RefreshTokenResponseDTO dto = new RefreshTokenResponseDTO(
                        "access-token",
                        "Bearer",
                        900,
                        "refresh-token",
                        43200
        );

        assertEquals("access-token", dto.token());
        assertEquals("Bearer", dto.tokenType());
        assertEquals(900, dto.expiresIn());
        assertEquals("refresh-token", dto.refreshToken());
        assertEquals(43200, dto.refreshTokenExpiresIn());
    }

    @Test
    void shouldAllowZeroExpirationValues() {

        RefreshTokenResponseDTO dto = new RefreshTokenResponseDTO(
                        "access-token",
                        "Bearer",
                        0,
                        "refresh-token",
                        0
        );

        assertEquals(0, dto.expiresIn());
        assertEquals(0, dto.refreshTokenExpiresIn());
    }

    @Test
    void shouldImplementEqualsAndHashCode() {

        RefreshTokenResponseDTO first = new RefreshTokenResponseDTO(
                        "access-token",
                        "Bearer",
                        900,
                        "refresh-token",
                        43200
        );

        RefreshTokenResponseDTO second = new RefreshTokenResponseDTO(
                        "access-token",
                        "Bearer",
                        900,
                        "refresh-token",
                        43200
        );

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldImplementToString() {

        RefreshTokenResponseDTO dto = new RefreshTokenResponseDTO(
                        "access-token",
                        "Bearer",
                        900,
                        "refresh-token",
                        43200
        );

        assertNotNull(dto.toString());
        assertTrue(dto.toString().contains("access-token"));
    }
}
