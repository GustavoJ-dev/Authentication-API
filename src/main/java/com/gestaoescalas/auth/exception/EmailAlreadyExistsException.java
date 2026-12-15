package com.gestaoescalas.auth.exception;

/**
 * Exceção lançada quando ocorre uma tentativa de cadastrar
 * um colaborador utilizando um e-mail que já está registrado.
 *
 * Herda o comportamento de {@link BusinessException}.
 */
public class EmailAlreadyExistsException extends BusinessException {

    /**
     * Cria uma exceção indicando que o e-mail já está cadastrado.
     *
     * @param email endereço de e-mail que já possui cadastro
     */
    public EmailAlreadyExistsException(String email) {

        super("Já existe um colaborador cadastrado com o e-mail: " + email);
    }
}
