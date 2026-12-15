package com.gestaoescalas.auth.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChangePasswordRequestDTOTest {

    private static Validator validator;
    private static ValidatorFactory factory;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidPasswords() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        "current-password",
                        "new-password-123"
                );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankCurrentPassword() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        " ",
                        "new-password-123"
                );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectBlankNewPassword() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        "current-password",
                        " "
                );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNewPasswordShorterThan12Characters() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        "current-password",
                        "short123"
                );

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNewPasswordWith12Characters() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        "current-password",
                        "123456789012"
                );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldAcceptNewPasswordWith72Characters() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        "current-password",
                        "a".repeat(72)
                );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void shouldRejectNewPasswordLongerThan72Characters() {
        ChangePasswordRequestDTO dto =
                new ChangePasswordRequestDTO(
                        "current-password",
                        "a".repeat(73)
                );

        assertFalse(validator.validate(dto).isEmpty());
    }
}
