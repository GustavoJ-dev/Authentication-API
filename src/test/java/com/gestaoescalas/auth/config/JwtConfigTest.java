package com.gestaoescalas.auth.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.oauth2.jwt.JwtClaimsSet.builder;

class JwtConfigTest {

    @TempDir
    Path tempDir;

    private JwtConfig jwtConfig;
    private RSAPrivateKey privateKey;
    private RSAPublicKey publicKey;
    private JwtProperties jwtProperties;

    @BeforeEach
    void setUp() throws Exception {


        jwtConfig = new JwtConfig();

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        privateKey = (RSAPrivateKey) keyPair.getPrivate();
        publicKey = (RSAPublicKey) keyPair.getPublic();

        Path privateKeyFile = tempDir.resolve("private.pem");
        Path publicKeyFile = tempDir.resolve("public.pem");

        Files.writeString(privateKeyFile, toPem(
                "PRIVATE KEY",
                privateKey.getEncoded()
        ));

        Files.writeString(publicKeyFile, toPem(
                "PUBLIC KEY",
                publicKey.getEncoded()
        ));

        org.springframework.test.util.ReflectionTestUtils.setField(
                jwtConfig, "privateKeyPath", privateKeyFile.toString()
        );

        org.springframework.test.util.ReflectionTestUtils.setField(
                jwtConfig, "publicKeyPath", publicKeyFile.toString()
        );
    }

    @Test
    void shouldLoadRsaPrivateKeyFromPem() throws Exception {

        RSAPrivateKey result = jwtConfig.rsaPrivateKey();

        assertNotNull(result);
        assertEquals(privateKey.getModulus(), result.getModulus());
        assertEquals(privateKey.getPrivateExponent(), result.getPrivateExponent());
    }

    @Test
    void shouldLoadRsaPublicKeyFromPem() throws Exception {

        RSAPublicKey result = jwtConfig.rsaPublicKey();

        assertNotNull(result);
        assertEquals(publicKey.getModulus(), result.getModulus());
        assertEquals(publicKey.getPublicExponent(), result.getPublicExponent());
    }

    @Test
    void shouldCreateJwtEncoder() {

        JwtEncoder encoder = jwtConfig.jwtEncoder(privateKey, publicKey);

        assertNotNull(encoder);
    }

    @Test
    void shouldCreateJwtDecoder() {

        jwtProperties = new JwtProperties(
                "shiftflow-auth",
                900
        );

        JwtDecoder decoder = jwtConfig.jwtDecoder(publicKey, jwtProperties);

        assertNotNull(decoder);
    }


    @Test
    void shouldRejectTokenWithInvalidIssuer() {

        JwtProperties jwtProperties = new JwtProperties("shiftflow-auth", 900);

        JwtEncoder encoder = jwtConfig.jwtEncoder(privateKey, publicKey);

        JwtDecoder decoder = jwtConfig.jwtDecoder(publicKey, jwtProperties);

        Instant now = Instant.now();

        Jwt token = encoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(SignatureAlgorithm.RS256).build(),
                        builder()
                                .issuer("wrong-issuer")
                                .issuedAt(now)
                                .expiresAt(now.plusSeconds(300))
                                .subject("test-user")
                                .build()
                )
        );

        assertThrows(
                JwtException.class,
                () -> decoder.decode(token.getTokenValue())
        );
    }


    private String toPem(String type, byte[] encoded) {
        String base64 = Base64.getMimeEncoder(
                64,
                new byte[]{'\n'}
        ).encodeToString(encoded);

        return "-----BEGIN " + type + "-----\n"
                + base64
                + "\n-----END " + type + "-----";
    }
}
