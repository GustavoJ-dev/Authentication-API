package com.gestaoescalas.auth.exception;

/**
 * Exceção lançada quando a senha atual informada pelo usuário
 * é inválida durante uma operação de alteração de senha.
 *
 * <p>Representa uma falha de validação das credenciais atuais
 * e herda o comportamento de {@link BusinessException}.</p>
 */
public class CurrentPasswordInvalidException extends BusinessException {

    /**
     * Cria uma exceção com a mensagem especificada.
     *
     * @param message mensagem que descreve a falha na validação da senha atual
     */
    public CurrentPasswordInvalidException(String message) {

        super(message);
    }
}
