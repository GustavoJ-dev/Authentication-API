package com.gestaoescalas.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO responsável por representar a solicitação de renovação
 * dos tokens de autenticação.
 *
 * @param refreshToken refresh token apresentado pelo cliente
 */
public record RefreshTokenRequestDTO(

        @NotBlank(message = "Refresh token é obrigatório.")
        String refreshToken
) {
}
