package com.gestaoescalas.auth.controller;

import com.gestaoescalas.auth.dto.*;
import com.gestaoescalas.auth.service.AuthenticationService;
import com.gestaoescalas.auth.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsável por disponibilizar os endpoints de cadastro
 * de colaboradores e autenticação do serviço.
 */
@RestController
@RequestMapping("/auth-service/v1/auth")
@RequiredArgsConstructor
@Tag(
        name = "Autenticação e Normalização de colaboradores",
        description = "Endpoints que realizam registros, logins, e trocas de senhas obrigatórias."
)
public class AuthController {

    private final EmployeeService employeeService;
    private final AuthenticationService authenticationService;

    /**
     * Realiza o cadastro de um novo colaborador.
     *
     * @param request dados necessários para o cadastro
     * @return resposta com os dados do colaborador criado e HTTP 201
     */
    @Operation(
            summary = "Cadastrar colaborador",
            description = "Registra um novo colaborador no sistema."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Colaborador cadastrado com sucesso"
    )
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/register")
    public ResponseEntity<EmployeeResponseDTO> register(
            @Valid
            @RequestBody
            EmployeeRequestDTO request){

        EmployeeResponseDTO response = employeeService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Autentica um colaborador e retorna os dados de acesso.
     *
     * @param request credenciais de autenticação
     * @return resposta contendo o token de autenticação
     */
    @Operation(
            summary = "Autenticar usuário",
            description = "Realiza login e retorna JWT",
            security = {}
    )
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @Valid
            @RequestBody
            LoginRequestDTO request){

        LoginResponseDTO response = authenticationService.authenticate(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Realiza a troca obrigatória de senha do colaborador autenticado.
     *
     * @param request solicitação contendo a nova senha
     * @param authentication contexto de autenticação do usuário atual
     * @return resposta HTTP 204 (No Content) após a troca bem-sucedida
     */
    @Operation(
            summary = "Alterar senha temporária",
            description = "Permite que o colaborador 'ADMIN' altere sua senha temporária para uma nova senha."
    )
    @ApiResponse(
            responseCode = "204",
            description = "Senha alterada com sucesso"
    )
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/change-password")
    public ResponseEntity<Void> changeTemporaryPassword(
            @Valid @RequestBody ChangePasswordRequestDTO request,
            Authentication authentication){

        Jwt jwt = (Jwt) authentication.getPrincipal();

        Long employeeId = Long.valueOf(jwt.getSubject());

        authenticationService.changeTemporaryPassword(
                employeeId,
                request
        );

        return ResponseEntity
                .noContent()
                .build();
    }

    /**
     * Renova os tokens de autenticação utilizando um refresh token válido.
     *
     * @param request solicitação contendo o refresh token atual
     * @return resposta contendo os novos tokens de autenticação
     */
    @Operation(
            summary = "Renovar tokens",
            description = "Gera um novo access token e um novo refresh token.",
            security = {}
    )
    @SecurityRequirements
    @PostMapping("/refresh")
    public ResponseEntity<RefreshTokenResponseDTO> refresh(
            @Valid @RequestBody RefreshTokenRequestDTO request){

        RefreshTokenResponseDTO response = authenticationService.refresh(request);

        return ResponseEntity.ok(response);
    }
}
