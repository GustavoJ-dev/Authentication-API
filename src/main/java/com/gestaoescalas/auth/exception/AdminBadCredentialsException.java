package com.gestaoescalas.auth.exception;

/**
 * Exceção de negócio utilizada quando as credenciais ou configurações
 * do administrador inicial são inválidas.
 *
 * <p>Permite interromper a inicialização da configuração do administrador
 * quando os dados fornecidos não atendem aos requisitos esperados.</p>
 */
public class AdminBadCredentialsException extends BusinessException {

    public AdminBadCredentialsException(String message) {

        super(message);
    }
}
