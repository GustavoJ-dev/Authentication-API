package com.gestaoescalas.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


/**
 * Representa os dados recebidos na requisição de cadastro de um colaborador.
 *
 * <p>Define os campos necessários para o cadastro e suas respectivas
 * validações, garantindo que as informações recebidas atendam aos
 * critérios estabelecidos pela aplicação.</p>
 *
 * @param name nome do colaborador, obrigatório e limitado a 150 caracteres.
 * @param email e-mail do colaborador, obrigatório, válido e limitado a 150 caracteres.
 * @param password senha do colaborador, obrigatória e com no mínimo 12 caracteres.
 */
@Schema(description = "Dados necessários para cadastrar um colaborador.")
public record EmployeeRequestDTO(

        @Schema(description = "Nome completo do colaborador.", example = "João da Silva")
        @NotBlank(message = "O nome é obrigatório!")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String name,

        @Schema(description = "E-mail do colaborador.", example = "joao@empresa.com")
        @NotBlank(message = "O e-mail é obrigatório!")
        @Email(message = "Informe um e-mail válido!")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @Schema(description = "Senha do colaborador.", example = "SenhaSegura123")
        @NotBlank(message = "A senha é obrigatória!")
        @Size(min = 12, message = "A senha deve ter pelo menos 12 caracteres.")
        String password
) {
}
