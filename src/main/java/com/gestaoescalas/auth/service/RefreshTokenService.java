package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.RefreshTokenProperties;
import com.gestaoescalas.auth.exception.InvalidRefreshTokenException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

/**
 * Serviço responsável pela geração, armazenamento, consumo e validação
 * de refresh tokens utilizando Redis.
 *
 * Os tokens são armazenados por meio de seus hashes, evitando persistir
 * o valor original no Redis.
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final String KEY_PREFIX = "refresh_token";

    private final StringRedisTemplate redisTemplate;
    private final RefreshTokenProperties properties;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Gera um refresh token criptograficamente seguro e armazena seu hash
     * associado ao identificador do colaborador no Redis.
     *
     * @param employeeId identificador do colaborador associado ao token
     * @return refresh token gerado para autenticação
     */
    public String generate(Long employeeId){

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String refreshToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = hashToken(refreshToken);

        redisTemplate.opsForValue().set(
                KEY_PREFIX + tokenHash,
                employeeId.toString(),
                Duration.ofSeconds(properties.expiration())
        );

        return refreshToken;
    }


    /**
     * Valida e consome um refresh token armazenado no Redis.
     *
     * O token é removido atomicamente durante o consumo, impedindo
     * sua reutilização após uma operação bem-sucedida.
     *
     * @param refreshToken refresh token apresentado pelo cliente
     * @return identificador do colaborador associado ao token
     * @throws InvalidRefreshTokenException caso o token seja inválido,
     *         expirado ou já tenha sido utilizado
     */
    public Long consume(String refreshToken){

        String tokenHash = hashToken(refreshToken);

        String employeeId = redisTemplate.opsForValue()
                .getAndDelete(KEY_PREFIX + tokenHash);

        if (employeeId == null){

            throw new InvalidRefreshTokenException("Refresh Token inválido ou expirado.");
        }

        return Long.valueOf(employeeId);
    }

    /**
     * Calcula o hash SHA-256 de um refresh token e codifica o resultado
     * utilizando Base64 URL-safe sem padding.
     *
     * @param token token original utilizado no cálculo do hash
     * @return hash codificado do token
     * @throws IllegalStateException caso não seja possível calcular o hash
     */
    private String hashToken(String token){

        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(hash);

        } catch (Exception exception) {

            throw new IllegalStateException("Não foi possível calcular o hash do token.", exception);
        }
    }
}
