package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.JwtProperties;
import com.gestaoescalas.auth.config.ServiceClientProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private ServiceClientProperties serviceClientProperties;

    @InjectMocks
    private JwtService jwtService;

    @Test
    void shouldGenerateTokenWithExpectedClaimsAndHeader() {

        when(jwtProperties.issuer()).thenReturn("https://auth.shiftflow.local");
        when(jwtProperties.expiration()).thenReturn(900L);

        Jwt jwt = mock(Jwt.class);

        when(jwt.getTokenValue()).thenReturn("fake-jwt-token");

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        String result = jwtService.generateToken(
                1L,
                "gustavo@email.com",
                "EMPLOYEE",
                false
        );

        assertEquals("fake-jwt-token", result);

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        JwtEncoderParameters parameters = captor.getValue();

        JwtClaimsSet claims = parameters.getClaims();

        assertEquals("https://auth.shiftflow.local", claims.getIssuer().toString());
        assertEquals("1", claims.getSubject());
        assertEquals("gustavo@email.com", claims.getClaim("email"));
        assertEquals("EMPLOYEE", claims.getClaim("role"));
        assertFalse((Boolean) claims.getClaim("must_change_password"));

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiresAt());

        assertEquals(
                900,
                claims.getExpiresAt().getEpochSecond()
                        - claims.getIssuedAt().getEpochSecond()
        );

        assertEquals(
                SignatureAlgorithm.RS256,
                parameters.getJwsHeader().getAlgorithm()
        );
    }

    @Test
    void shouldGenerateTokenWhenPasswordChangeIsRequired() {

        when(jwtProperties.issuer()).thenReturn("https://auth.shiftflow.local");
        when(jwtProperties.expiration()).thenReturn(900L);

        Jwt jwt = mock(Jwt.class);

        when(jwt.getTokenValue()).thenReturn("temporary-token");

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        String result = jwtService.generateToken(
                1L,
                "gustavo@email.com",
                "EMPLOYEE",
                true
        );

        assertEquals("temporary-token", result);

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        JwtClaimsSet claims = captor.getValue().getClaims();

        assertTrue((Boolean) claims.getClaim("must_change_password"));
    }

    @Test
    void shouldGenerateServiceTokenWithExpectedClaimsAndHeader() {

        when(jwtProperties.issuer()).thenReturn("https://auth.shiftflow.local");
        when(serviceClientProperties.serviceClientId())
                .thenReturn("schedule-service");

        Jwt jwt = mock(Jwt.class);

        when(jwt.getTokenValue()).thenReturn("service-jwt-token");

        when(jwtEncoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        String result = jwtService.generateServiceToken();

        assertEquals("service-jwt-token", result);

        ArgumentCaptor<JwtEncoderParameters> captor =
                ArgumentCaptor.forClass(JwtEncoderParameters.class);

        verify(jwtEncoder).encode(captor.capture());

        JwtEncoderParameters parameters = captor.getValue();

        JwtClaimsSet claims = parameters.getClaims();

        assertEquals(
                "https://auth.shiftflow.local",
                claims.getIssuer().toString()
        );

        assertEquals("schedule-service", claims.getSubject());
        assertEquals("service", claims.getClaim("token_type"));
        assertEquals("schedule-service", claims.getClaim("client_id"));

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiresAt());

        assertEquals(
                300,
                claims.getExpiresAt().getEpochSecond()
                        - claims.getIssuedAt().getEpochSecond()
        );

        assertEquals(
                SignatureAlgorithm.RS256,
                parameters.getJwsHeader().getAlgorithm()
        );
    }
}