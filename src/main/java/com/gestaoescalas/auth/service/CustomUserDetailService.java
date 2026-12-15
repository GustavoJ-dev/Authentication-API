package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import com.gestaoescalas.auth.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Serviço responsável por localizar colaboradores e fornecer
 * suas informações ao mecanismo de autenticação do Spring Security.
 *
 * <p>Implementa {@link UserDetailsService}, permitindo que o Spring Security
 * consulte os dados do colaborador, incluindo e-mail, senha criptografada,
 * permissões e status da conta.</p>
 *
 * <p>A classe utiliza {@link EmployeeRepository} para buscar os registros
 * persistidos no banco de dados.</p>
 */
@Service
@RequiredArgsConstructor
@NullMarked
public class CustomUserDetailService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    /**
     * Busca um colaborador pelo e-mail e converte seus dados
     * para uma implementação de {@link UserDetails}.
     *
     * @param email endereço de e-mail utilizado na identificação do colaborador
     * @return detalhes de autenticação e autorização do colaborador
     * @throws UsernameNotFoundException caso o colaborador não seja encontrado
     */
    @Override
    public UserDetails loadUserByUsername(String email)  {

        Employee employee = employeeRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(()-> new UsernameNotFoundException("Colaborador não encontrado."));

        return new CustomUserDetails(employee);
    }
}
