package com.gestaoescalas.auth.exception;

/**
 * Exceção lançada quando uma operação de alteração de senha é solicitada,
 * mas o usuário não possui uma alteração de senha pendente ou obrigatória.
 *
 * <p>Herda o comportamento de {@link BusinessException}.</p>
 */
public class PasswordChangeNotRequiredException extends BusinessException {

    /**
     * Cria uma exceção com a mensagem especificada.
     *
     * @param message mensagem que descreve o motivo pelo qual a alteração
     * de senha não é necessária
     */
    public PasswordChangeNotRequiredException(String message) {

        super(message);
    }
}
