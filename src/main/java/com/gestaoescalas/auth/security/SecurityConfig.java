package com.gestaoescalas.auth.security;

import com.gestaoescalas.auth.config.ServiceClientProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

/**
 * Configura as políticas de segurança da aplicação,
 * estabelecendo regras de autenticação e autorização
 * para os endpoints do serviço.
 *
 * <p>Define uma cadeia de filtros baseada em JWT,
 * desabilita o gerenciamento de sessões HTTP e configura
 * as permissões de acesso conforme as autoridades dos usuários
 * e dos serviços internos.</p>
 *
 * <p>Também habilita a segurança em nível de método e configura
 * a conversão das informações presentes nos tokens JWT
 * em autoridades reconhecidas pelo Spring Security.</p>
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ServiceClientProperties serviceClientProperties;

    /**
     * Define e configura a cadeia de filtros de segurança HTTP.
     *
     * <p>Estabelece as regras de autorização para os endpoints,
     * permitindo acesso público às rotas de autenticação,
     * renovação de tokens, emissão de tokens internos,
     * documentação Swagger e verificações de saúde do Actuator.</p>
     *
     * <p>Também restringe os endpoints administrativos,
     * as operações de alteração obrigatória de senha e
     * as rotas internas utilizadas pelos microsserviços.</p>
     *
     * <p>Configura a aplicação para operar sem estado de sessão
     * e utiliza o OAuth2 Resource Server para validar tokens JWT.</p>
     *
     * @param http objeto utilizado para configurar a segurança HTTP
     * @return cadeia de filtros de segurança configurada
     * @throws Exception caso ocorra um erro durante a configuração
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth-service/v1/auth/login",
                                "/auth-service/v1/auth/refresh")
                        .permitAll()

                        .requestMatchers("/auth-service/v1/auth/register")
                        .hasAuthority("ROLE_ADMIN")

                        .requestMatchers(HttpMethod.POST, "/auth-service/v1/admins")
                        .hasRole("ADMIN")

                        .requestMatchers("/auth-service/v1/auth/change-password"
                        ).hasAuthority("ROLE_PASSWORD_CHANGE_REQUIRED")

                        .requestMatchers("/auth-service/v1/internal/token")
                        .permitAll()

                        .requestMatchers("/auth-service/v1/internal/**"
                        ).hasAuthority("ROLE_SCHEDULE_SERVICE")

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll()

                        .requestMatchers("/actuator/health",
                                "/actuator/health/**")
                        .permitAll()

                        .anyRequest().hasAnyAuthority("ROLE_ADMIN", "ROLE_EMPLOYEE")
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    /**
     * Configura a conversão das informações presentes no JWT
     * em autoridades reconhecidas pelo Spring Security.
     *
     * <p>A conversão considera o tipo do token e suas respectivas
     * claims para determinar as permissões concedidas:</p>
     *
     * <ul>
     *     <li>Tokens de serviço identificados como {@code service}
     *     e pertencentes ao cliente configurado recebem a autoridade
     *     {@code ROLE_SCHEDULE_SERVICE}.</li>
     *
     *     <li>Tokens que indicam a necessidade de troca obrigatória
     *     de senha recebem a autoridade
     *     {@code ROLE_PASSWORD_CHANGE_REQUIRED}.</li>
     *
     *     <li>Tokens de usuários recebem a autoridade correspondente
     *     ao papel informado na claim {@code role}.</li>
     * </ul>
     *
     * @return conversor responsável por extrair as autoridades
     *         de autorização do JWT
     */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            String tokenType = jwt.getClaimAsString("token_type");
            String clientId = jwt.getClaimAsString("client_id");

            if ("service".equals(tokenType) && serviceClientProperties.serviceClientId().equals(clientId)){

                return List.of(new SimpleGrantedAuthority("ROLE_SCHEDULE_SERVICE"));
            }

            Boolean mustChange = jwt.getClaim("must_change_password");

            if (Boolean.TRUE.equals(mustChange)){

                return List.of(new SimpleGrantedAuthority("ROLE_PASSWORD_CHANGE_REQUIRED"));
            }

            String role = jwt.getClaimAsString("role");

            return List.of(new SimpleGrantedAuthority("ROLE_" + role));
        });

        return converter;
    }
}