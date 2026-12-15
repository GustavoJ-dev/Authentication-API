package com.gestaoescalas.auth.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.refresh-token")
public record RefreshTokenProperties(

        @Min(value = 1, message = "A expiração do refresh token deve ser maior que zero.")
        long expiration
) {
}
