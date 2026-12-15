package com.gestaoescalas.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO responsável por transportar os dados necessários
 * para a alteração da senha do colaborador.
 *
 * @param currentPassword senha atual do colaborador
 * @param newPassword nova senha desejada, com tamanho entre
 *                    12 e 72 caracteres
 */
@Schema(description = "Dados necessários para alteração da senha do colaborador.")
public record ChangePasswordRequestDTO(

        @Schema(description = "Senha atual do colaborador.", example = "SenhaAtual123")
        @NotBlank(message = "A senha atual é obrigatória!")
        String currentPassword,

        @Schema(description = "Nova senha do colaborador. Deve possuir entre 12 e 72 caracteres.",
                example = "MinhaNovaSenha123")
        @NotBlank(message = "A nova senha é obrigatória")
        @Size(min = 12, max = 72,
                message = "A nova senha deve ter entre 12 e 72 caracteres")
        String newPassword
) {
}
