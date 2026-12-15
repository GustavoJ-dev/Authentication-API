package com.gestaoescalas.auth.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtPropertiesTest {

    private static ValidatorFactory factory;
    private static Validator validator;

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
    void shouldAcceptValidProperties() {
        JwtProperties properties = new JwtProperties(
                "auth-service",
                3600
        );

        assertTrue(validator.validate(properties).isEmpty());
    }

    @Test
    void shouldRejectBlankIssuer() {
        JwtProperties properties = new JwtProperties(
                " ",
                3600
        );

        assertFalse(validator.validate(properties).isEmpty());
    }

    @Test
    void shouldRejectZeroExpiration() {
        JwtProperties properties = new JwtProperties(
                "auth-service",
                0
        );

        assertFalse(validator.validate(properties).isEmpty());
    }

    @Test
    void shouldRejectNegativeExpiration() {
        JwtProperties properties = new JwtProperties(
                "auth-service",
                -1
        );

        assertFalse(validator.validate(properties).isEmpty());
    }
}

