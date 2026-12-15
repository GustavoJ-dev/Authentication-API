package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordChangeNotRequiredExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "A alteração de senha não é necessária";

        PasswordChangeNotRequiredException exception = new PasswordChangeNotRequiredException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        PasswordChangeNotRequiredException exception = new PasswordChangeNotRequiredException("Erro");

        assertInstanceOf(BusinessException.class, exception);
    }
}
