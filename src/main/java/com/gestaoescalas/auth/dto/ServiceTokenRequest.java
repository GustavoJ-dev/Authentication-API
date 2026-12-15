package com.gestaoescalas.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Representa a requisição de autenticação de um cliente de serviço
 * para obtenção de um token JWT utilizado na comunicação
 * entre microsserviços.
 *
 * <p>Contém o identificador e o segredo do cliente,
 * ambos obrigatórios para autenticação.</p>
 *
 * @param clientId identificador do cliente de serviço
 * @param clientSecret segredo utilizado para autenticar o cliente
 */
@Schema(description = "Credenciais utilizadas para autenticação entre microsserviços.")
public record ServiceTokenRequest(

        @Schema(description = "Identificador do cliente de serviço.", example = "schedule-service")
        @NotBlank
        String clientId,

        @Schema(description = "Segredo utilizado para autenticar o cliente.", example = "********")

        @NotBlank
        String clientSecret
) {
}
