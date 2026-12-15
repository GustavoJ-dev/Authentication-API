package com.gestaoescalas.auth.config;

import com.gestaoescalas.auth.service.CustomUserDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configura os componentes responsáveis pelo processo de autenticação
 * da aplicação utilizando o Spring Security.
 *
 * <p>Disponibiliza o provedor de autenticação baseado em usuários
 * cadastrados no sistema e o gerenciador responsável por coordenar
 * o processo de autenticação.</p>
 *
 * @see CustomUserDetailService
 * @see PasswordEncoder
 * @see AuthenticationManager
 */
@Configuration
@RequiredArgsConstructor
public class AuthenticationConfig {

    private final CustomUserDetailService userDetailService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Configura o provedor de autenticação da aplicação.
     *
     * <p>Utiliza o {@link CustomUserDetailService} para carregar os dados
     * do colaborador e o {@link PasswordEncoder} para verificar
     * a senha informada durante a autenticação.</p>
     *
     * @return provedor de autenticação configurado com o serviço
     * de usuários e o codificador de senhas.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(){

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * Disponibiliza o gerenciador de autenticação do Spring Security.
     *
     * <p>Obtém o {@link AuthenticationManager} a partir da configuração
     * de autenticação fornecida pelo Spring Security, permitindo que
     * outros componentes da aplicação executem processos de autenticação.</p>
     *
     * @param configuration configuração de autenticação gerenciada pelo Spring Security.
     * @return gerenciador responsável por coordenar o processo de autenticação.
     * @throws Exception caso ocorra algum erro ao obter o gerenciador de autenticação.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception{

        return configuration.getAuthenticationManager();
    }
}
