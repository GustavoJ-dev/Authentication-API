package com.gestaoescalas.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO responsável por representar a resposta retornada
 * após a renovação bem-sucedida dos tokens de autenticação.
 *
 * @param token novo token JWT de acesso
 * @param tokenType tipo do token de autenticação
 * @param expiresIn tempo de expiração do access token em segundos
 * @param refreshToken novo refresh token
 * @param refreshTokenExpiresIn tempo de expiração do refresh token em segundos
 */
@Schema(description = "Resposta retornada após a renovação dos tokens.")
public record RefreshTokenResponseDTO(

        String token,
        String tokenType,
        long expiresIn,
        String refreshToken,
        long refreshTokenExpiresIn
) {
}
