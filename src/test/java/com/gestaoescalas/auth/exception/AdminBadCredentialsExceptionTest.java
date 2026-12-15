package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminBadCredentialsExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "Credenciais do administrador inválidas.";

        AdminBadCredentialsException exception =
                new AdminBadCredentialsException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        AdminBadCredentialsException exception =
                new AdminBadCredentialsException("Erro de configuração.");

        assertInstanceOf(BusinessException.class, exception);
    }

    @Test
    void shouldBeInstanceOfRuntimeException() {

        AdminBadCredentialsException exception =
                new AdminBadCredentialsException("Erro de autenticação.");

        assertInstanceOf(RuntimeException.class, exception);
    }
}
