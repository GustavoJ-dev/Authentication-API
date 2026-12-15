package com.gestaoescalas.auth.exception;

/**
 * Exceção lançada quando o principal obtido do contexto de autenticação
 * não corresponde ao tipo esperado durante uma operação de segurança.
 *
 * <p>Representa uma inconsistência no contexto de autenticação
 * e herda o comportamento de {@link BusinessException}.</p>
 */
public class UnexpectedAuthenticationPrincipalException extends BusinessException {

    /**
     * Cria uma exceção com a mensagem especificada.
     *
     * @param message mensagem que descreve a inconsistência
     * encontrada no principal de autenticação
     */
    public UnexpectedAuthenticationPrincipalException(String message) {

        super(message);
    }
}
