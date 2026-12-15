
package com.gestaoescalas.auth.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeRequestDTOTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory =
                Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @Test
    void shouldAcceptValidEmployeeRequest() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO(
                "Gustavo Silva",
                "gustavo@email.com",
                "senha1234567"
        );

        Set<ConstraintViolation<EmployeeRequestDTO>> violations =
                validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectBlankName() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO(
                "",
                "gustavo@email.com",
                "senha123"
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString().equals("name"))
        );
    }

    @Test
    void shouldRejectInvalidEmail() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO(
                "Gustavo",
                "email-invalido",
                "senha123"
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v ->
                                v.getPropertyPath().toString().equals("email"))
        );
    }

    @Test
    void shouldRejectPasswordWithLessThanTwelveCharacters() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO(
                "Gustavo",
                "gustavo@email.com",
                "1234567"
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("password"))
        );
    }

    @Test
    void shouldRejectNameLongerThan150Characters() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO(
                "a".repeat(151),
                "gustavo@email.com",
                "senha123"
        );

        var violations = validator.validate(dto);

        assertTrue(
                violations.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("name"))
        );
    }
}
