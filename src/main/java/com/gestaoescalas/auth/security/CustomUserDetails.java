package com.gestaoescalas.auth.security;

import com.gestaoescalas.auth.entity.Employee;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Representa os detalhes de autenticação e autorização de um colaborador
 * no contexto do Spring Security.
 *
 * <p>Implementa {@link UserDetails} para fornecer as informações necessárias
 * à autenticação, ao controle de permissões e à verificação do estado da conta.</p>
 */
@NullMarked
@Getter
public class CustomUserDetails implements UserDetails {

    private final Long employeeId;
    private final String email;
    private final String password;
    private final String role;
    private final boolean active;
    private final boolean mustChangePassword;

    /**
     * Cria os detalhes de segurança a partir de uma entidade colaborador.
     *
     * @param employee entidade contendo os dados do colaborador
     */
    public CustomUserDetails(Employee employee) {
        this.employeeId = employee.getId();
        this.email = employee.getEmail();
        this.password = employee.getPassword();
        this.role = employee.getRole().name();
        this.active = employee.isActive();
        this.mustChangePassword = employee.isMustChangePassword();
    }

    /**
     * Retorna as autoridades associadas ao colaborador.
     *
     * <p>Quando existe uma troca obrigatória de senha, concede somente
     * a autoridade necessária para realizar essa operação. Caso contrário,
     * retorna a autoridade correspondente ao papel do colaborador.</p>
     *
     * @return coleção de autoridades reconhecidas pelo Spring Security
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        if (mustChangePassword) {
            return List.of(
                    new SimpleGrantedAuthority("ROLE_PASSWORD_CHANGE_REQUIRED")
            );
        }

        return List.of(
                new SimpleGrantedAuthority("ROLE_" + role)
        );
    }

    /**
     * Retorna o email utilizado como identificador de autenticação.
     *
     * @return email do colaborador
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Verifica se a conta do colaborador está habilitada.
     *
     * @return {@code true} se o colaborador estiver ativo,
     *         {@code false} caso contrário
     */
    @Override
    public boolean isEnabled() {
        return active;
    }
}