package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.JwtProperties;
import com.gestaoescalas.auth.config.ServiceClientProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Serviço responsável pela geração de tokens JWT utilizados
 * na autenticação e autorização dos colaboradores.
 *
 * Utiliza um JwtEncoder para assinar os tokens e JwtProperties
 * para obter as configurações de emissor e expiração.
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;
    private final ServiceClientProperties serviceClientProperties;

    /**
     * Gera um token JWT contendo as informações de identificação
     * e autorização do colaborador.
     *
     * <p>Define o emissor, identificador do colaborador, instante
     * de emissão, expiração, email, perfil de autorização e
     * necessidade de troca obrigatória de senha.</p>
     *
     * <p>O token é assinado utilizando o algoritmo RS256.</p>
     *
     * @param employeeId identificador do colaborador
     * @param email email associado ao colaborador
     * @param role perfil de autorização do colaborador
     * @param mustChangePassword indica se o colaborador deve
     *                           realizar a troca obrigatória de senha
     * @return token JWT assinado e serializado
     */
    public String generateToken(Long employeeId, String email, String role, boolean mustChangePassword){

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(jwtProperties.expiration());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(employeeId.toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("email", email)
                .claim("role", role)
                .claim("must_change_password", mustChangePassword)
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public String generateServiceToken(){

        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(300);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject("schedule-service")
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("token_type", "service")
                .claim("client_id", serviceClientProperties.serviceClientId())
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
