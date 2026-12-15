package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailAlreadyExistsExceptionTest {

    @Test
    void shouldCreateExceptionWithEmailMessage() {

        String email = "teste@email.com";

        EmailAlreadyExistsException exception =
                new EmailAlreadyExistsException(email);

        assertEquals(
                "Já existe um colaborador cadastrado com o e-mail: " + email,
                exception.getMessage()
        );
    }

    @Test
    void shouldBeInstanceOfBusinessException() {

        EmailAlreadyExistsException exception =
                new EmailAlreadyExistsException("teste@email.com");

        assertInstanceOf(BusinessException.class, exception);
    }
}
