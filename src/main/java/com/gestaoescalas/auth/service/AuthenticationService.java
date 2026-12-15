package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.JwtProperties;
import com.gestaoescalas.auth.config.RefreshTokenProperties;
import com.gestaoescalas.auth.dto.*;
import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.exception.*;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import com.gestaoescalas.auth.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * Serviço responsável pela autenticação de colaboradores,
 * geração e renovação de tokens JWT e gerenciamento da troca
 * obrigatória de senha.
 *
 * <p>Utiliza o {@link AuthenticationManager} para delegar o processo
 * de autenticação ao Spring Security e o {@link JwtService} para
 * gerar tokens associados aos colaboradores autenticados.</p>
 *
 * <p>Também utiliza o {@link RefreshTokenService} para gerar,
 * consumir e rotacionar refresh tokens, permitindo a renovação
 * da autenticação sem exigir um novo login.</p>
 *
 * <p>Verifica as condições de acesso do colaborador, garantindo
 * que usuários com troca obrigatória de senha concluam essa etapa
 * antes de receberem um refresh token.</p>
 */

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenProperties refreshTokenProperties;

    /**
     * Autentica um colaborador utilizando suas credenciais e gera
     * um token JWT para acesso aos recursos protegidos.
     *
     * @param request DTO contendo o email e a senha do colaborador
     * @return resposta contendo o token JWT, seu tipo,
     *         tempo de expiração e indicação de troca obrigatória de senha
     * @throws UnexpectedAuthenticationPrincipalException caso o principal autenticado
     *                               não corresponda ao tipo esperado
     */
    public LoginResponseDTO authenticate(LoginRequestDTO request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {

            throw new UnexpectedAuthenticationPrincipalException("Tipo de principal autenticado inesperado!");
        }

        boolean mustChangePassword = userDetails.isMustChangePassword();

        String accessToken = jwtService.generateToken(
                userDetails.getEmployeeId(),
                userDetails.getUsername(),
                userDetails.getRole(),
                mustChangePassword
        );

        String refreshToken = null;
        long refreshTokenExpiresIn = 0;

        if (!mustChangePassword) {

            refreshToken = refreshTokenService.generate(userDetails.getEmployeeId());

            refreshTokenExpiresIn = refreshTokenProperties.expiration();
        }

        return new LoginResponseDTO(
                accessToken,
                "Bearer",
                jwtProperties.expiration(),
                mustChangePassword,
                refreshToken,
                refreshTokenExpiresIn
        );
    }

    /**
     * Realiza a troca obrigatória de senha de um colaborador.
     *
     * <p>Verifica a existência do colaborador, a obrigatoriedade
     * da alteração, a validade da senha atual e se a nova senha
     * é diferente da senha anterior.</p>
     *
     * <p>Após as validações, atualiza a senha utilizando o
     * codificador configurado e desativa a exigência de troca.</p>
     *
     * @param employeeId identificador do colaborador
     * @param request DTO contendo a senha atual e a nova senha
     * @throws UsernameNotFoundException caso o colaborador não exista
     * @throws PasswordChangeNotRequiredException caso não exista troca obrigatória pendente
     * @throws CurrentPasswordInvalidException caso a senha atual seja inválida
     * @throws PasswordReuseException caso a nova senha seja igual à atual
     */
    @Transactional
    public void changeTemporaryPassword(Long employeeId, ChangePasswordRequestDTO request) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Colaborador não encontrado!")
                );

        if (!employee.isMustChangePassword()) {

            throw new PasswordChangeNotRequiredException("A troca obrigatória de senha não está pendente.");
        }

        if (!passwordEncoder.matches(
                request.currentPassword(),
                employee.getPassword())) {

            throw new CurrentPasswordInvalidException("A senha atual é inválida.");
        }

        if (request.currentPassword().equals(request.newPassword())) {

            throw new PasswordReuseException("A nova senha deve ser diferente da atual.");
        }

        employee.completePasswordChange(
                passwordEncoder.encode(request.newPassword())
        );
    }

    /**
     * Renova os tokens de autenticação de um colaborador.
     *
     * <p>Consome o refresh token apresentado, verifica se o colaborador
     * associado continua ativo e não possui troca obrigatória de senha
     * pendente. Em seguida, gera um novo access token e um novo
     * refresh token.</p>
     *
     * @param request DTO contendo o refresh token atual
     * @return resposta contendo os novos tokens de autenticação
     * @throws InvalidRefreshTokenException caso o token seja inválido,
     *         expirado, reutilizado ou associado a um colaborador
     *         que não pode renovar sua autenticação
     */
    public RefreshTokenResponseDTO refresh(RefreshTokenRequestDTO request){

        Long employeeId = refreshTokenService.consume(request.refreshToken());

        Employee employee = employeeRepository.findById(employeeId)
                .filter(Employee::isActive)
                .filter(employee1 -> !employee1.isMustChangePassword())
                .orElseThrow(()-> new InvalidRefreshTokenException(
                        "Não foi possível renovar a autenticação."));

        String accessToken = jwtService.generateToken(
                employee.getId(),
                employee.getEmail(),
                employee.getRole().name(),
                employee.isMustChangePassword()
        );

        String newRefreshToken = refreshTokenService.generate(employee.getId());


        return new RefreshTokenResponseDTO(
                accessToken,
                "Bearer",
                jwtProperties.expiration(),
                newRefreshToken,
                refreshTokenProperties.expiration()
        );
    }
}