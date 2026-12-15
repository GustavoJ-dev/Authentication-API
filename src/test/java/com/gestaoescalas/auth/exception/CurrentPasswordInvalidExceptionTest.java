package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrentPasswordInvalidExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "A senha atual está incorreta";

        CurrentPasswordInvalidException exception = new CurrentPasswordInvalidException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        CurrentPasswordInvalidException exception = new CurrentPasswordInvalidException("Erro");

        assertInstanceOf(BusinessException.class, exception);
    }
}
