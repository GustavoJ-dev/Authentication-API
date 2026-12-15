package com.gestaoescalas.auth.exception;

/**
 * Exceção de negócio lançada quando um refresh token é inválido,
 * expirado ou já foi utilizado.
 */
public class InvalidRefreshTokenException extends BusinessException{

    public InvalidRefreshTokenException(String message) {

        super(message);
    }
}
