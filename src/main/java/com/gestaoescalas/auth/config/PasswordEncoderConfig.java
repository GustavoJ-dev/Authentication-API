package com.gestaoescalas.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuração responsável por disponibilizar o codificador de senhas
 * utilizado pela aplicação.
 *
 * <p>Define um {@link BCryptPasswordEncoder} como implementação de
 * {@link PasswordEncoder}, permitindo armazenar senhas de forma segura
 * por meio de hashing com BCrypt.</p>
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * Cria e disponibiliza o codificador de senhas no contexto do Spring.
     *
     * <p>O BCrypt gera um hash da senha original e utiliza um salt
     * para dificultar ataques baseados em senhas pré-computadas.</p>
     *
     * @return implementação de {@link PasswordEncoder} baseada em BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder(){

        return new BCryptPasswordEncoder();
    }
}
