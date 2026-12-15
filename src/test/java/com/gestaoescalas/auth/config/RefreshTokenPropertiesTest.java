package com.gestaoescalas.auth.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RefreshTokenPropertiesTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @Test
    void shouldAcceptValidExpiration() {

        RefreshTokenProperties properties = new RefreshTokenProperties(43200);

        var violations = validator.validate(properties);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectZeroExpiration() {

        RefreshTokenProperties properties = new RefreshTokenProperties(0);

        var violations = validator.validate(properties);

        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
    }

    @Test
    void shouldRejectNegativeExpiration() {

        RefreshTokenProperties properties = new RefreshTokenProperties(-100);

        var violations = validator.validate(properties);

        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
    }
}
