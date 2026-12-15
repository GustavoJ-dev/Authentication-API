package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvalidServiceCredentialsExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "Credenciais do serviço inválidas";

        InvalidServiceCredentialsException exception = new InvalidServiceCredentialsException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        InvalidServiceCredentialsException exception = new InvalidServiceCredentialsException("Erro");

        assertInstanceOf(BusinessException.class, exception);
    }
}
