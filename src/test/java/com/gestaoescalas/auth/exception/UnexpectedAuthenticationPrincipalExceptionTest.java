package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UnexpectedAuthenticationPrincipalExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        String message = "Principal de autenticação inesperado";

        UnexpectedAuthenticationPrincipalException exception = new UnexpectedAuthenticationPrincipalException(message);

        assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        UnexpectedAuthenticationPrincipalException exception = new UnexpectedAuthenticationPrincipalException("Erro");

        assertInstanceOf(BusinessException.class, exception);
    }
}
