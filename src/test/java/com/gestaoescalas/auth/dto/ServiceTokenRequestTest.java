package com.gestaoescalas.auth.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ServiceTokenRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldCreateRequestWithValidCredentials() {

        ServiceTokenRequest request = new ServiceTokenRequest("schedule-service", "secret");

        assertEquals("schedule-service", request.clientId());
        assertEquals("secret", request.clientSecret());
    }

    @Test
    void shouldNotHaveViolationsWhenCredentialsAreValid() {

        ServiceTokenRequest request = new ServiceTokenRequest("schedule-service", "secret");

        Set<?> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectBlankClientId() {

        ServiceTokenRequest request = new ServiceTokenRequest(" ", "secret");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankClientSecret() {

        ServiceTokenRequest request = new ServiceTokenRequest("schedule-service", " ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBothBlankCredentials() {

        ServiceTokenRequest request = new ServiceTokenRequest("", "");

        assertEquals(2, validator.validate(request).size());
    }
}

