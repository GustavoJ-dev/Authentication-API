package com.gestaoescalas.auth.dto;

import com.gestaoescalas.auth.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Representa os dados de um colaborador retornados pela API.
 *
 * <p>Centraliza as informações públicas do colaborador, permitindo
 * que os dados sejam enviados nas respostas HTTP sem expor
 * informações sensíveis, como a senha armazenada.</p>
 *
 * @param id identificador único do colaborador.
 * @param name nome do colaborador.
 * @param email endereço de e-mail do colaborador.
 * @param role papel de acesso do colaborador no sistema.
 * @param active indica se o colaborador está ativo.
 * @param createdAt data e hora em que o cadastro foi criado.
 * @param updatedAt data e hora da última atualização do cadastro.
 */
@Schema(description = "Dados públicos de um colaborador retornados pela API.")
public record EmployeeResponseDTO(

        @Schema(description = "Identificador único do colaborador.", example = "15")
        Long id,


        @Schema(description = "Nome completo do colaborador.", example = "João da Silva")
        String name,

        @Schema(description = "E-mail cadastrado do colaborador.", example = "joao@empresa.com")
        String email,

        @Schema(description = "Papel de acesso do colaborador.", example = "EMPLOYEE")
        Role role,

        @Schema(description = "Indica se o colaborador está ativo.", example = "true")
        boolean active,

        @Schema(description = "Data e hora de criação do cadastro.",
                example = "2026-12-10T14:30:00")
        LocalDateTime createdAt,

        @Schema(description = "Data e hora da última atualização do cadastro.",
                example = "2026-12-10T15:45:00")
        LocalDateTime updatedAt
) {
}
