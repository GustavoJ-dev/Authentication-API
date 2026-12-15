package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InvalidRefreshTokenExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "Refresh Token inválido ou expirado.";

        InvalidRefreshTokenException exception =
                new InvalidRefreshTokenException(message);

        assertEquals(message, exception.getMessage());
    }
}
