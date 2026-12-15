package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller responsável por disponibilizar endpoints
 * relacionados à consulta de colaboradores.
 */
@RestController
@RequestMapping("/auth-service/v1/internal/employees")
@RequiredArgsConstructor
@Tag(
        name = "Verificação de Inatividade",
        description = "Endpoints para verificação de colaboradores ativos."
)
public class EmployeeController {

    private final EmployeeService employeeService;


    /**
     * Verifica se um colaborador existe e está ativo.
     *
     * @param employeeId identificador do colaborador.
     * @return resposta indicando se o colaborador está ativo.
     */
    @Operation(
            summary = "Consultar status do colaborador",
            description = "Verifica se um colaborador está ativo no sistema a partir do seu identificador."
    )
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("{employeeId}/status")
    public ResponseEntity<Map<String, Boolean>> isEmployeeActive(
            @PathVariable Long employeeId){

        boolean active = employeeService.isEmployeeActive(employeeId);
        return ResponseEntity.ok(Map.of("active", active));
    }
}
