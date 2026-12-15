package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BusinessExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        BusinessException exception =
                new BusinessException("Erro de negócio");

        assertEquals("Erro de negócio", exception.getMessage());
    }

    @Test
    void shouldCreateExceptionWithMessageAndCause() {

        Throwable cause = new RuntimeException("Erro original");

        BusinessException exception =
                new BusinessException("Erro de negócio", cause);

        assertEquals("Erro de negócio", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
