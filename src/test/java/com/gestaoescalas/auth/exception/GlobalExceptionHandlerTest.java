package com.gestaoescalas.auth.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.MethodParameter;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleBusinessException() {

        BusinessException exception =
                new BusinessException("Erro de negócio");

        ResponseEntity<Map<String, String>> response =
                handler.handleBusinessException(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "Erro de negócio",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandleValidationException() throws NoSuchMethodException {

        Object target = new Object();
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(target, "target");

        bindingResult.addError(new FieldError(
                        "target",
                        "email",
                        "email inválido")
        );

        MethodParameter methodParameter = new MethodParameter(
                        GlobalExceptionHandlerTest.class
                                .getDeclaredMethod("dummyMethod"),
                        -1
        );

        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(
                        methodParameter,
                        bindingResult
        );

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(
                "Erro de validação dos dados",
                response.getBody().get("message")
        );

        Map<String, String> errors =
                (Map<String, String>) response.getBody().get("errors");

        assertEquals("email inválido", errors.get("email"));
    }

    @Test
    void shouldKeepFirstValidationMessageWhenFieldHasMultipleErrors() throws NoSuchMethodException {

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "target");

        bindingResult.addError(
                new FieldError("target", "email", "Email obrigatório")
        );

        bindingResult.addError(
                new FieldError("target", "email", "Email inválido")
        );

        MethodParameter methodParameter = new MethodParameter(GlobalExceptionHandlerTest.class
                                .getDeclaredMethod("dummyMethod"),
                        -1);

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(
                        methodParameter,
                        bindingResult
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleValidationException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        @SuppressWarnings("unchecked")
        Map<String, String> errors =
                (Map<String, String>) response.getBody().get("errors");

        assertEquals("Email obrigatório", errors.get("email"));
    }

    @Test
    void shouldHandleUnexpectedAuthenticationPrincipal() {

        UnexpectedAuthenticationPrincipalException exception = new UnexpectedAuthenticationPrincipalException(
                        "Tipo de principal autenticado inesperado.");

        ResponseEntity<Map<String, String>> response =
                handler.handleUnexpectedAuthenticationPrincipal(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                exception.getMessage(),
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandleInvalidServiceCredentials() {

        InvalidServiceCredentialsException exception = new InvalidServiceCredentialsException(
                "Credenciais de serviço inválidas.");

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidServiceCredentials(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                exception.getMessage(),
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandlePasswordChangeNotRequired() {

        PasswordChangeNotRequiredException exception =
                new PasswordChangeNotRequiredException(
                        "Não existe troca de senha pendente."
                );

        ResponseEntity<Map<String, String>> response =
                handler.handlePasswordChangeNotRequire(exception);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                exception.getMessage(),
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandlePasswordReuse() {

        PasswordReuseException exception = new PasswordReuseException("A nova senha não pode ser igual à atual.");

        ResponseEntity<Map<String, String>> response =
                handler.handlePasswordReuse(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                exception.getMessage(),
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandleCurrentPasswordInvalid() {

        CurrentPasswordInvalidException exception = new CurrentPasswordInvalidException("Senha atual inválida.");

        ResponseEntity<Map<String, String>> response =
                handler.handleCurrentPasswordInvalid(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                exception.getMessage(),
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturnUnauthorizedWhenUsernameNotFound() {
        UsernameNotFoundException exception =
                new UsernameNotFoundException("Colaborador não encontrado.");

        GlobalExceptionHandler globalExceptionHandler = new GlobalExceptionHandler();

        ResponseEntity<Map<String, String>> response =
                globalExceptionHandler.handleUsernameNotFound(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(
                "E-mail ou senha inválidos.",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturnUnauthorizedWhenRefreshTokenIsInvalid() {

        InvalidRefreshTokenException exception =
                new InvalidRefreshTokenException(
                        "Refresh Token inválido ou expirado."
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidRefreshToken(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                "Refresh Token inválido ou expirado.",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldReturnInternalServerErrorWhenIllegalStateOccurs() {

        IllegalStateException exception =
                new IllegalStateException("Internal error");

        ResponseEntity<Map<String, String>> response =
                handler.handleIllegalState(exception);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertNotNull(response.getBody());

        assertEquals(
                "Ocorreu um erro interno ao processar a solicitação.",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandleAdminBadCredentials() {

        AdminBadCredentialsException exception = new AdminBadCredentialsException(
                "Credenciais do administrador inicial inválidas.");

        ResponseEntity<Map<String, String>> response =
                handler.handleAdminBadCredentials(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals(
                exception.getMessage(),
                response.getBody().get("message")
        );
    }

    void dummyMethod() {
    }
}

