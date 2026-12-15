package com.gestaoescalas.auth.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServiceClientPropertiesTest {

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
    void shouldCreatePropertiesWithValidCredentials() {

        ServiceClientProperties properties = new ServiceClientProperties(
                        "schedule-service",
                        "secret"
        );

        assertEquals("schedule-service", properties.serviceClientId());
        assertEquals("secret", properties.serviceClientSecret());
    }

    @Test
    void shouldNotHaveViolationsWhenCredentialsAreValid() {

        ServiceClientProperties properties = new ServiceClientProperties(
                        "schedule-service",
                        "secret"
        );

        assertTrue(validator.validate(properties).isEmpty());
    }

    @Test
    void shouldRejectBlankServiceClientId() {

        ServiceClientProperties properties = new ServiceClientProperties(
                        " ",
                        "secret"
        );

        assertEquals(1, validator.validate(properties).size());
    }

    @Test
    void shouldRejectBlankServiceClientSecret() {

        ServiceClientProperties properties = new ServiceClientProperties(
                        "schedule-service",
                        " "
        );

        assertEquals(1, validator.validate(properties).size());
    }

    @Test
    void shouldRejectBothBlankCredentials() {

        ServiceClientProperties properties = new ServiceClientProperties(
                        "",
                        ""
        );

        assertEquals(2, validator.validate(properties).size());
    }
}
