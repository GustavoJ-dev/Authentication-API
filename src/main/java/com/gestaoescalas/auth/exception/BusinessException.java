package com.gestaoescalas.auth.exception;

/**
 * Exceção de negócio utilizada para representar erros relacionados
 * às regras e validações específicas da aplicação.
 *
 * Permite informar uma mensagem descritiva e, opcionalmente,
 * preservar a causa original da exceção.
 */
public class BusinessException extends RuntimeException {


    public BusinessException(String message) {

        super(message);
    }

    public BusinessException(String message, Throwable cause) {

        super(message, cause);
    }
}
