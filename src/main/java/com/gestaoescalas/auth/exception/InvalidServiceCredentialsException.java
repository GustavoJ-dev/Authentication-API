package com.gestaoescalas.auth.exception;

/**
 * Exceção lançada quando as credenciais de autenticação de um cliente
 * de serviço são inválidas durante uma tentativa de comunicação
 * entre microsserviços.
 *
 * <p>Esta exceção representa uma falha de autenticação de cliente
 * de serviço e herda o comportamento de {@link BusinessException}.</p>
 */
public class InvalidServiceCredentialsException extends BusinessException {

    /**
     * Cria uma exceção com a mensagem especificada.
     *
     * @param message mensagem que descreve o motivo da falha de autenticação
     */
    public InvalidServiceCredentialsException(String message) {

        super(message);
    }

}
