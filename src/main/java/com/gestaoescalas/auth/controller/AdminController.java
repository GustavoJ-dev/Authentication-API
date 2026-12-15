package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.EmployeeRequestDTO;
import com.gestaoescalas.auth.dto.EmployeeResponseDTO;
import com.gestaoescalas.auth.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsável pelo gerenciamento do cadastro de administradores.
 *
 * <p>Disponibiliza endpoints para registro de administradores,
 * restringindo o acesso a usuários com perfil ADMIN.</p>
 */
@RestController
@RequestMapping("/auth-service/v1/admins")
@RequiredArgsConstructor
@Tag(
        name = "Registro de ADMINs",
        description = "Endpoint para registros de colaboradores Administradores."
)
public class AdminController {

    private final EmployeeService employeeService;

    /**
     * Registra um novo administrador no sistema.
     *
     * @param request DTO contendo os dados necessários para o cadastro
     * @return resposta HTTP 201 contendo os dados do administrador criado
     */
    @Operation(
            summary = "Cadastrar administrador",
            description = "Registra um novo administrador no sistema. Requer autenticação e autorização com perfil" +
                    " ADMIN."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Administrador cadastrado com sucesso"
    )
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmployeeResponseDTO> registerAdmin(
            @Valid @RequestBody EmployeeRequestDTO request){

        EmployeeResponseDTO response = employeeService.registerAdmin(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
