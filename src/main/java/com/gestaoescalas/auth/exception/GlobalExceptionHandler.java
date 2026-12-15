package com.gestaoescalas.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handler global responsável por interceptar exceções da aplicação
 * e convertê-las em respostas HTTP padronizadas.
 *
 * Centraliza o tratamento de exceções de negócio e erros de validação,
 * evitando a necessidade de implementar esse tratamento individualmente
 * nos controllers.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata exceções relacionadas às regras de negócio.
     *
     * @param exception exceção de negócio lançada pela aplicação
     * @return resposta HTTP 409 Conflict contendo a mensagem do erro
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> handleBusinessException(BusinessException exception){

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata erros de validação dos argumentos recebidos pelas requisições.
     *
     * Agrupa as mensagens de validação por campo e retorna uma resposta
     * HTTP 400 Bad Request com os detalhes dos erros encontrados.
     *
     * @param exception exceção contendo os erros de validação
     * @return resposta HTTP 400 com uma mensagem geral e os erros por campo
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception){

        Map<String, String> erros = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        error -> error.getDefaultMessage(),
                        (first, second) -> first
                ));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "message", "Erro de validação dos dados", "errors", erros
                ));
    }

    /**
     * Trata inconsistências no principal de autenticação,
     * indicando uma falha inesperada no contexto de segurança.
     *
     * @param exception exceção contendo os detalhes da inconsistência
     * @return resposta HTTP 500 (Internal Server Error)
     */
    @ExceptionHandler(UnexpectedAuthenticationPrincipalException.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedAuthenticationPrincipal(
            UnexpectedAuthenticationPrincipalException exception) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata falhas de autenticação de clientes de serviço
     * decorrentes de credenciais inválidas.
     *
     * @param exception exceção contendo os detalhes da falha
     * @return resposta HTTP 401 (Unauthorized)
     */
    @ExceptionHandler(InvalidServiceCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleInvalidServiceCredentials(
            InvalidServiceCredentialsException exception) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata tentativas de alteração de senha quando
     * nenhuma alteração é necessária.
     *
     * @param exception exceção contendo os detalhes da ocorrência
     * @return resposta HTTP 409 (Conflict)
     */
    @ExceptionHandler(PasswordChangeNotRequiredException.class)
    public ResponseEntity<Map<String, String>> handlePasswordChangeNotRequire(
            PasswordChangeNotRequiredException exception) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata tentativas de reutilização de senha,
     * contrariando as regras de alteração de credenciais.
     *
     * @param exception exceção contendo os detalhes da ocorrência
     * @return resposta HTTP 400 (Bad Request)
     */
    @ExceptionHandler(PasswordReuseException.class)
    public ResponseEntity<Map<String, String>> handlePasswordReuse(
            PasswordReuseException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata falhas de validação da senha atual
     * durante operações de alteração de credenciais.
     *
     * @param exception exceção contendo os detalhes da falha
     * @return resposta HTTP 401 (Unauthorized)
     */
    @ExceptionHandler(CurrentPasswordInvalidException.class)
    public ResponseEntity<Map<String, String>> handleCurrentPasswordInvalid(
            CurrentPasswordInvalidException exception) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUsernameNotFound(
            UsernameNotFoundException exception) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "E-mail ou senha inválidos."));
    }

    /**
     * Trata credenciais iniciais de administrador
     * durante sua criação no banco.
     *
     * @param exception exceção contendo os detalhes da ocorrência
     * @return resposta HTTP 400 (Bad Request)
     */
    @ExceptionHandler(AdminBadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleAdminBadCredentials(
            AdminBadCredentialsException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", exception.getMessage()));
    }


    /**
     * Trata exceções relacionadas a refresh tokens inválidos, expirados
     * ou que já foram utilizados.
     *
     * @param exception exceção lançada durante a validação do refresh token
     * @return resposta HTTP 401 (Unauthorized) com a mensagem da exceção
     */
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRefreshToken(
            InvalidRefreshTokenException exception){

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", exception.getMessage()));
    }

    /**
     * Trata falhas inesperadas relacionadas a estados inválidos
     * durante o processamento da aplicação.
     *
     * @param exception exceção que representa o estado inesperado
     * @return resposta HTTP 500 (Internal Server Error) com uma mensagem genérica
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalState(
            IllegalStateException exception){

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Ocorreu um erro interno ao processar a solicitação."));
    }
}
