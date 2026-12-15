package com.gestaoescalas.auth.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Representa as propriedades de autenticação utilizadas na comunicação
 * entre microsserviços.
 *
 * <p>As propriedades são carregadas da configuração da aplicação
 * utilizando o prefixo {@code app.security} e validadas durante
 * a inicialização do contexto.</p>
 *
 * @param serviceClientId identificador do cliente de serviço
 * @param serviceClientSecret segredo utilizado para autenticar
 * o cliente de serviço
 */
@Validated
@ConfigurationProperties(prefix = "app.security")
public record ServiceClientProperties(

        @NotBlank
        String serviceClientId,

        @NotBlank
        String serviceClientSecret
) {}
