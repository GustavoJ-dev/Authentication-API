package com.gestaoescalas.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO responsável por representar a resposta retornada
 * após uma autenticação bem-sucedida.
 *
 * <p>Contém o token de acesso JWT utilizado para autenticar
 * as requisições do usuário e, quando permitido, um refresh token
 * utilizado para renovar a autenticação sem exigir um novo login.</p>
 *
 * <p>Quando o colaborador precisa realizar a troca obrigatória
 * de senha, o refresh token não é emitido. Nesse caso, o usuário
 * deve concluir a alteração de senha antes de renovar sua sessão.</p>
 *
 * @param accessToken token JWT de acesso emitido para o usuário
 * @param tokenType tipo do token de autenticação (Bearer)
 * @param expiresIn tempo de validade do access token em segundos
 * @param mustChangePassword indica se o usuário deve realizar
 *                           a troca obrigatória de senha
 * @param refreshToken token opaco utilizado para renovar a sessão;
 *                     pode ser nulo quando houver troca obrigatória
 *                     de senha
 * @param refreshTokenExpiresIn tempo de validade do refresh token
 *                              em segundos; será zero quando
 *                              o refresh token não for emitido
 */
@Schema(description = "Resposta retornada após autenticação do usuário.")
public record LoginResponseDTO (

        @Schema(description = "Token JWT utilizado para autenticação nas requisições.",
                example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,

        @Schema(description = "Tipo de token utilizado na autenticação.",
                example = "Bearer")
        String tokenType,

        @Schema(description = "Tempo de validade do token em segundos.",
                example = "3600")
        long expiresIn,

        @Schema(description = "Indica se o colaborador precisa alterar a senha temporária.",
                example = "true")
        boolean mustChangePassword,

        @Schema(description = "Refresh token. Será nulo quando houver troca obrigatória de senha.",
                example = "a1b2c3...")
        String refreshToken,

        @Schema(description = "Tempo de validade do refresh token em segundos.",
                example = "43200")
        long refreshTokenExpiresIn
){
}
