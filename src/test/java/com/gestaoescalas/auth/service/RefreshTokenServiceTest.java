package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.RefreshTokenProperties;
import com.gestaoescalas.auth.exception.InvalidRefreshTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RefreshTokenServiceTest {

    private StringRedisTemplate redisTemplate;
    private ValueOperations<String, String> valueOperations;
    private RefreshTokenProperties properties;
    private RefreshTokenService refreshTokenService;

    @BeforeEach
    void setUp() {

        redisTemplate = mock(StringRedisTemplate.class);
        valueOperations = mock(ValueOperations.class);
        properties = new RefreshTokenProperties(43200);

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        refreshTokenService =
                new RefreshTokenService(redisTemplate, properties);
    }

    @Test
    void shouldGenerateRefreshTokenSuccessfully() {

        String refreshToken = refreshTokenService.generate(1L);

        assertNotNull(refreshToken);
        assertFalse(refreshToken.isBlank());

        verify(valueOperations).set(
                startsWith("refresh_token"),
                eq("1"),
                any(Duration.class)
        );
    }

    @Test
    void shouldGenerateUniqueRefreshTokens() {

        String firstToken = refreshTokenService.generate(1L);
        String secondToken = refreshTokenService.generate(1L);

        assertNotEquals(firstToken, secondToken);
    }

    @Test
    void shouldStoreRefreshTokenWithConfiguredExpiration() {

        refreshTokenService.generate(1L);

        verify(valueOperations).set(
                anyString(),
                eq("1"),
                eq(java.time.Duration.ofSeconds(43200))
        );
    }

    @Test
    void shouldStoreHashedTokenInsteadOfOriginalToken() {

        String refreshToken = refreshTokenService.generate(1L);

        verify(valueOperations).set(
                argThat(key -> key.startsWith("refresh_token")
                        && !key.contains(refreshToken)),
                eq("1"),
                any(Duration.class)
        );
    }

    @Test
    void shouldConsumeValidRefreshTokenSuccessfully() {

        when(valueOperations.getAndDelete(anyString()))
                .thenReturn("15");

        Long employeeId = refreshTokenService.consume("valid-refresh-token");

        assertEquals(15L, employeeId);

        verify(valueOperations).getAndDelete(anyString());
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenDoesNotExist() {

        when(valueOperations.getAndDelete(anyString()))
                .thenReturn(null);

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> refreshTokenService.consume("invalid-token")
        );
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenWasAlreadyConsumed() {

        when(valueOperations.getAndDelete(anyString()))
                .thenReturn("15")
                .thenReturn(null);

        assertEquals(
                15L,
                refreshTokenService.consume("refresh-token")
        );

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> refreshTokenService.consume("refresh-token")
        );
    }

    @Test
    void shouldUseHashedTokenAsRedisKeyWhenConsuming() throws Exception {

        String refreshToken = "refresh-token";

        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(refreshToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        String expectedHash = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(hash);

        when(valueOperations.getAndDelete(anyString()))
                .thenReturn("15");

        refreshTokenService.consume(refreshToken);

        verify(valueOperations).getAndDelete(
                "refresh_token" + expectedHash
        );
    }

    @Test
    void shouldGenerateRefreshTokenUsingUrlSafeBase64() {

        String refreshToken = refreshTokenService.generate(1L);

        assertDoesNotThrow(() ->
                Base64.getUrlDecoder().decode(refreshToken)
        );

        assertFalse(refreshToken.contains("+"));
        assertFalse(refreshToken.contains("/"));
        assertFalse(refreshToken.contains("="));
    }

    @Test
    void shouldGenerateRefreshTokenWith256BitsOfRandomness() {

        String refreshToken = refreshTokenService.generate(1L);

        byte[] decodedToken = Base64.getUrlDecoder()
                .decode(refreshToken);

        assertEquals(32, decodedToken.length);
    }

    @Test
    void shouldStoreExactSha256HashAsRedisKeyWhenGenerating() throws Exception {

        String refreshToken = refreshTokenService.generate(1L);

        byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(refreshToken.getBytes(StandardCharsets.UTF_8));

        String expectedHash = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(hash);

        verify(valueOperations).set(
                eq("refresh_token" + expectedHash),
                eq("1"),
                eq(Duration.ofSeconds(43200))
        );
    }
}