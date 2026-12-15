package com.gestaoescalas.auth.exception;

/**
 * Exceção lançada quando o usuário tenta definir uma nova senha
 * que corresponde à senha atualmente utilizada ou a uma senha
 * anteriormente registrada, contrariando as regras de reutilização.
 *
 * <p>Herda o comportamento de {@link BusinessException}.</p>
 */
public class PasswordReuseException extends BusinessException {

    /**
     * Cria uma exceção com a mensagem especificada.
     *
     * @param message mensagem que descreve a violação da política
     * de reutilização de senhas
     */
    public PasswordReuseException(String message) {

        super(message);
    }
}
