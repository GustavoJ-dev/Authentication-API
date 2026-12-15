
package com.gestaoescalas.auth.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRequestDTOTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @Test
    void shouldAcceptValidLoginRequest() {

        LoginRequestDTO dto = new LoginRequestDTO(
                "gustavo@email.com",
                "senha"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankEmail() {

        LoginRequestDTO dto = new LoginRequestDTO(
                "",
                "senha"
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString().equals("email"))
        );
    }

    @Test
    void shouldRejectInvalidEmail() {

        LoginRequestDTO dto = new LoginRequestDTO(
                "email-invalido",
                "senha"
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString().equals("email"))
        );
    }

    @Test
    void shouldRejectBlankPassword() {

        LoginRequestDTO dto = new LoginRequestDTO(
                "gustavo@email.com",
                ""
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("password"))
        );
    }
}
