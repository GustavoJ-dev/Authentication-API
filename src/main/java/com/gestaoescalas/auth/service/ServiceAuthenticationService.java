package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.ServiceClientProperties;
import com.gestaoescalas.auth.exception.InvalidServiceCredentialsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Serviço responsável pela autenticação de clientes internos
 * utilizando credenciais configuradas na aplicação.
 *
 * <p>Valida o identificador e o segredo do cliente e, quando
 * as credenciais são válidas, solicita a geração de um JWT
 * destinado à comunicação entre serviços.</p>
 */
@Service
@RequiredArgsConstructor
public class ServiceAuthenticationService {

    private final ServiceClientProperties serviceClientProperties;
    private final JwtService jwtService;

    /**
     * Autentica um cliente de serviço utilizando suas credenciais.
     *
     * @param clientId identificador do cliente
     * @param clientSecret segredo de autenticação do cliente
     * @return token JWT gerado após autenticação bem-sucedida
     * @throws InvalidServiceCredentialsException caso o identificador
     *         ou segredo informado seja inválido
     */
    public String authenticate(String clientId, String clientSecret){

        if (!serviceClientProperties.serviceClientId().equals(clientId)){

            throw new InvalidServiceCredentialsException("Credênciais de serviço inválidas.");
        }

        boolean secretMatches = MessageDigest.isEqual(
                serviceClientProperties.serviceClientSecret()
                        .getBytes(StandardCharsets.UTF_8),
                clientSecret.getBytes(StandardCharsets.UTF_8)
        );

        if (!secretMatches){

            throw new InvalidServiceCredentialsException("Credênciais de serviço inválidas.");
        }

        return jwtService.generateServiceToken();
    }
}
