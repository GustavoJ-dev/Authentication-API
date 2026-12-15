package com.gestaoescalas.auth.config;

import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.exception.AdminBadCredentialsException;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

/**
 * Configuração responsável pela inicialização da conta
 * padrão de administrador da aplicação.
 *
 * <p>Caso já exista um administrador com o email configurado,
 * nenhuma alteração será realizada na conta existente.</p>
 *
 * <p>Caso o administrador não exista, uma nova conta será criada
 * com a senha criptografada e a troca obrigatória de senha habilitada.</p>
 */
@Configuration
@RequiredArgsConstructor
public class InitialAdminConfig {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${initial-admin.name}")
    private String name;

    @Value("${initial-admin.email}")
    private String email;

    @Value("${initial-admin.password}")
    private String password;

    /**
     * Cria o administrador inicial caso não exista uma conta
     * com o email configurado.
     *
     * <p>Contas existentes não são modificadas, garantindo que
     * reinicializações da aplicação não reativem a troca obrigatória
     * de senha.</p>
     *
     * @return executor responsável pela inicialização do administrador
     */
    @Bean
    CommandLineRunner createInitialAdmin() {
        return args -> {

            if (name == null || name.isBlank()) {

                throw new AdminBadCredentialsException("O nome do administrador inicial não pode ser vazio.");
            }


            if (email == null || email.isBlank()) {

                throw new AdminBadCredentialsException("O e-mail do administrador inicial não pode ser vazio.");
            }

            String normalizedEmail = email
                    .trim()
                    .toLowerCase(Locale.ROOT);

            if (!normalizedEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                throw new AdminBadCredentialsException("O e-mail do administrador inicial possui formato inválido.");
            }

            if (password == null || password.isBlank() || password.length() < 12) {

                throw new AdminBadCredentialsException("A senha inicial deve possuir pelo menos 12 caracteres " +
                        "e não pode estar vazia.");
            }



            if (employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                return;
            }

            Employee admin = new Employee(
                    name.trim(),
                    normalizedEmail,
                    passwordEncoder.encode(password),
                    Role.ADMIN,
                    true
            );

            admin.requirePasswordChange();

            employeeRepository.save(admin);
        };
    }
}