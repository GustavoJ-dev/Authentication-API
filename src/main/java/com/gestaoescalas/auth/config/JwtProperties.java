package com.gestaoescalas.auth.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Configura e valida as propriedades relacionadas à autenticação JWT
 * definidas no arquivo de configuração da aplicação.
 *
 * @param issuer identificação do emissor dos tokens JWT, não pode ser nula ou vazia
 * @param expiration tempo de expiração dos tokens JWT, deve ser positivo
 */
@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(

        @NotBlank
        String issuer,

        @Positive
        long expiration
) {
}
