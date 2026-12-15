package com.gestaoescalas.auth.config;

import com.gestaoescalas.auth.security.CustomUserDetails;
import com.gestaoescalas.auth.service.CustomUserDetailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationConfigTest {

    @Mock
    private CustomUserDetailService userDetailService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthenticationConfig authenticationConfig;

    @Test
    void shouldCreateAuthenticationProvider() {

        DaoAuthenticationProvider provider =
                authenticationConfig.authenticationProvider();

        assertNotNull(provider);
    }

    @Test
    void shouldAuthenticateUserWithValidCredentials() {

        UserDetails userDetails = mock(CustomUserDetails.class);

        when(userDetailService.loadUserByUsername("user@email.com"))
                .thenReturn(userDetails);

        when(userDetails.getUsername()).thenReturn("user@email.com");
        when(userDetails.getPassword()).thenReturn("encoded-password");
        when(userDetails.isEnabled()).thenReturn(true);
        when(userDetails.isAccountNonLocked()).thenReturn(true);
        when(userDetails.isAccountNonExpired()).thenReturn(true);
        when(userDetails.isCredentialsNonExpired()).thenReturn(true);

        when(passwordEncoder.matches("plain-password", "encoded-password"))
                .thenReturn(true);

        DaoAuthenticationProvider provider =
                authenticationConfig.authenticationProvider();

        Authentication authentication = provider.authenticate(
                new UsernamePasswordAuthenticationToken(
                        "user@email.com",
                        "plain-password"
                )
        );

        assertNotNull(authentication);
        assertTrue(authentication.isAuthenticated());
        assertEquals("user@email.com", authentication.getName());

        verify(userDetailService).loadUserByUsername("user@email.com");
        verify(passwordEncoder).matches(
                "plain-password",
                "encoded-password"
        );
    }

    @Test
    void shouldCreateAuthenticationManager() throws Exception {

        AuthenticationManager expectedManager =
                mock(AuthenticationManager.class);

        AuthenticationConfiguration configuration =
                mock(AuthenticationConfiguration.class);

        when(configuration.getAuthenticationManager())
                .thenReturn(expectedManager);

        AuthenticationManager manager =
                authenticationConfig.authenticationManager(configuration);

        assertNotNull(manager);
        assertSame(expectedManager, manager);

        verify(configuration).getAuthenticationManager();
    }
}
