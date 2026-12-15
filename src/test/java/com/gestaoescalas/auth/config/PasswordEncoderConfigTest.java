package com.gestaoescalas.auth.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderConfigTest {

    private final PasswordEncoderConfig config =
            new PasswordEncoderConfig();

    @Test
    void shouldCreateBCryptPasswordEncoder() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertNotNull(encoder);
        assertInstanceOf(BCryptPasswordEncoder.class, encoder);
    }

    @Test
    void shouldEncodePassword() {
        PasswordEncoder encoder = config.passwordEncoder();

        String encodedPassword = encoder.encode("my-password");

        assertNotNull(encodedPassword);
        assertNotEquals("my-password", encodedPassword);
    }

    @Test
    void shouldMatchEncodedPassword() {
        PasswordEncoder encoder = config.passwordEncoder();

        String encodedPassword = encoder.encode("my-password");

        assertTrue(encoder.matches("my-password", encodedPassword));
    }

    @Test
    void shouldNotMatchDifferentPassword() {
        PasswordEncoder encoder = config.passwordEncoder();

        String encodedPassword = encoder.encode("my-password");

        assertFalse(encoder.matches("wrong-password", encodedPassword));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        PasswordEncoder encoder = config.passwordEncoder();

        String firstHash = encoder.encode("my-password");
        String secondHash = encoder.encode("my-password");

        assertNotEquals(firstHash, secondHash);

        assertTrue(encoder.matches("my-password", firstHash));
        assertTrue(encoder.matches("my-password", secondHash));
    }
}
