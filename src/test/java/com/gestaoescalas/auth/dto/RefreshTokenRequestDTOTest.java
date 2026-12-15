package com.gestaoescalas.auth.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenRequestDTOTest {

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
    void shouldAcceptValidRefreshToken() {

        RefreshTokenRequestDTO dto = new RefreshTokenRequestDTO("valid-refresh-token");

        Set<ConstraintViolation<RefreshTokenRequestDTO>> violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectNullRefreshToken() {

        RefreshTokenRequestDTO dto = new RefreshTokenRequestDTO(null);

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString()
                                        .equals("refreshToken"))
        );
    }

    @Test
    void shouldRejectBlankRefreshToken() {

        RefreshTokenRequestDTO dto = new RefreshTokenRequestDTO("");

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString()
                                        .equals("refreshToken"))
        );
    }

    @Test
    void shouldRejectRefreshTokenContainingOnlyWhitespace() {

        RefreshTokenRequestDTO dto = new RefreshTokenRequestDTO("   ");

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString()
                                        .equals("refreshToken"))
        );
    }
}
