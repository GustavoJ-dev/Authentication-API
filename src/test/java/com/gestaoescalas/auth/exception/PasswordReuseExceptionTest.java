package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordReuseExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "A nova senha não pode ser igual à anterior";

        PasswordReuseException exception = new PasswordReuseException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        PasswordReuseException exception = new PasswordReuseException("Erro");

        assertInstanceOf(BusinessException.class, exception);
    }
}
