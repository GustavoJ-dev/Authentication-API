package com.gestaoescalas.auth.service;

import com.gestaoescalas.auth.config.JwtProperties;
import com.gestaoescalas.auth.config.RefreshTokenProperties;
import com.gestaoescalas.auth.dto.ChangePasswordRequestDTO;
import com.gestaoescalas.auth.dto.LoginRequestDTO;
import com.gestaoescalas.auth.dto.LoginResponseDTO;
import com.gestaoescalas.auth.dto.RefreshTokenRequestDTO;
import com.gestaoescalas.auth.dto.RefreshTokenResponseDTO;
import com.gestaoescalas.auth.entity.Employee;
import com.gestaoescalas.auth.enums.Role;
import com.gestaoescalas.auth.exception.CurrentPasswordInvalidException;
import com.gestaoescalas.auth.exception.InvalidRefreshTokenException;
import com.gestaoescalas.auth.exception.PasswordChangeNotRequiredException;
import com.gestaoescalas.auth.exception.UnexpectedAuthenticationPrincipalException;
import com.gestaoescalas.auth.repository.EmployeeRepository;
import com.gestaoescalas.auth.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private RefreshTokenProperties refreshTokenProperties;

    @InjectMocks
    private AuthenticationService authenticationService;

    // ==========================================
    // TESTES ORIGINAIS — LOGIN
    // ==========================================

    @Test
    void shouldAuthenticateSuccessfullyAndGenerateToken() {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "12345678"
        );

        CustomUserDetails userDetails = mock(CustomUserDetails.class);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);
        when(jwtProperties.expiration()).thenReturn(900L);

        when(userDetails.getEmployeeId()).thenReturn(1L);
        when(userDetails.getUsername()).thenReturn("gustavo@email.com");
        when(userDetails.getRole()).thenReturn(Role.EMPLOYEE.name());
        when(userDetails.isMustChangePassword()).thenReturn(false);

        when(refreshTokenService.generate(1L)).thenReturn("fake-refresh-token");

        when(refreshTokenProperties.expiration()).thenReturn(43200L);

        when(jwtService.generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                false
        )).thenReturn("fake-jwt-token");

        LoginResponseDTO response = authenticationService.authenticate(request);

        assertNotNull(response);
        assertEquals("fake-jwt-token", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
        assertFalse(response.mustChangePassword());

        assertEquals("fake-refresh-token", response.refreshToken());
        assertEquals(43200L, response.refreshTokenExpiresIn());

        verify(refreshTokenService).generate(1L);

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(jwtService).generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                false
        );
    }

    @Test
    void shouldThrowExceptionWhenPrincipalIsUnexpected() {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "12345678"
        );

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal())
                .thenReturn("unexpected-principal");

        assertThrows(
                UnexpectedAuthenticationPrincipalException.class,
                () -> authenticationService.authenticate(request)
        );

        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
    }

    @Test
    void shouldThrowUsernameNotFoundExceptionWhenUserDoesNotExist() {

        var request = new LoginRequestDTO(
                "usuario@email.com",
                "senha"
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new UsernameNotFoundException("Colaborador não encontrado."));

        assertThrows(
                UsernameNotFoundException.class,
                () -> authenticationService.authenticate(request)
        );

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void shouldRefreshTokensSuccessfully() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("old-refresh-token");

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        employee.setId(1L);

        when(refreshTokenService.consume("old-refresh-token")).thenReturn(1L);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        when(jwtService.generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                false
        )).thenReturn("new-access-token");

        when(refreshTokenService.generate(1L)).thenReturn("new-refresh-token");

        when(jwtProperties.expiration()).thenReturn(900L);
        when(refreshTokenProperties.expiration()).thenReturn(43200L);

        RefreshTokenResponseDTO response = authenticationService.refresh(request);

        assertNotNull(response);
        assertEquals("new-access-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900L, response.expiresIn());
        assertEquals("new-refresh-token", response.refreshToken());
        assertEquals(43200L, response.refreshTokenExpiresIn());

        verify(refreshTokenService).consume("old-refresh-token");
        verify(jwtService).generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                false
        );
        verify(refreshTokenService).generate(1L);
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenIsInvalid() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("invalid-token");

        when(refreshTokenService.consume("invalid-token"))
                .thenThrow(new InvalidRefreshTokenException(
                        "Refresh Token inválido ou expirado."
                ));

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> authenticationService.refresh(request)
        );

        verify(employeeRepository, never()).findById(anyLong());
        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
        verify(refreshTokenService, never()).generate(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotExist() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("valid-refresh-token");

        when(refreshTokenService.consume("valid-refresh-token")).thenReturn(1L);
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> authenticationService.refresh(request)
        );

        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
        verify(refreshTokenService, never()).generate(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsInactive() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("valid-refresh-token");

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                false
        );

        employee.setId(1L);

        when(refreshTokenService.consume("valid-refresh-token")).thenReturn(1L);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> authenticationService.refresh(request)
        );

        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
        verify(refreshTokenService, never()).generate(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenEmployeeMustChangePassword() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("valid-refresh-token");

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        employee.setId(1L);
        employee.requirePasswordChange();

        when(refreshTokenService.consume("valid-refresh-token")).thenReturn(1L);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThrows(
                InvalidRefreshTokenException.class,
                () -> authenticationService.refresh(request)
        );

        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
        verify(refreshTokenService, never()).generate(anyLong());
    }

    @Test
    void shouldConsumeOldTokenAndGenerateNewRefreshToken() {

        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("old-refresh-token");

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.ADMIN,
                true
        );

        employee.setId(10L);

        when(refreshTokenService.consume("old-refresh-token")).thenReturn(10L);
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));

        when(jwtService.generateToken(
                10L,
                "gustavo@email.com",
                Role.ADMIN.name(),
                false
        )).thenReturn("rotated-access-token");

        when(refreshTokenService.generate(10L)).thenReturn("rotated-refresh-token");

        when(jwtProperties.expiration()).thenReturn(900L);
        when(refreshTokenProperties.expiration()).thenReturn(43200L);

        RefreshTokenResponseDTO response = authenticationService.refresh(request);

        assertEquals("rotated-refresh-token", response.refreshToken());

        verify(refreshTokenService).consume("old-refresh-token");
        verify(refreshTokenService).generate(10L);
    }

    @Test
    void shouldAuthenticateSuccessfullyWhenPasswordChangeIsRequired() {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "temporary-password"
        );

        CustomUserDetails userDetails = mock(CustomUserDetails.class);

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(userDetails.getEmployeeId()).thenReturn(1L);
        when(userDetails.getUsername()).thenReturn("gustavo@email.com");
        when(userDetails.getRole()).thenReturn(Role.EMPLOYEE.name());
        when(userDetails.isMustChangePassword()).thenReturn(true);

        when(jwtService.generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                true
        )).thenReturn("temporary-access-token");

        when(jwtProperties.expiration()).thenReturn(900L);

        LoginResponseDTO response = authenticationService.authenticate(request);

        assertNotNull(response);
        assertEquals("temporary-access-token", response.accessToken());
        assertTrue(response.mustChangePassword());

        assertNull(response.refreshToken());
        assertEquals(0L, response.refreshTokenExpiresIn());

        verify(refreshTokenService, never()).generate(anyLong());
        verify(jwtService).generateToken(
                1L,
                "gustavo@email.com",
                Role.EMPLOYEE.name(),
                true
        );
    }

    @Test
    void shouldPropagateBadCredentialsExceptionWhenCredentialsAreInvalid() {

        LoginRequestDTO request = new LoginRequestDTO(
                "gustavo@email.com",
                "wrong-password"
        );

        when(authenticationManager.authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        )).thenThrow(new BadCredentialsException("Credenciais inválidas."));

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.authenticate(request)
        );

        verify(jwtService, never()).generateToken(
                anyLong(),
                anyString(),
                anyString(),
                anyBoolean()
        );
    }

    @Test
    void shouldChangeTemporaryPasswordSuccessfully() {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                "Temporary123",
                "NewSecurePassword123"
        );

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-old-password",
                Role.EMPLOYEE,
                true
        );

        employee.setId(1L);
        employee.requirePasswordChange();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(passwordEncoder.matches(
                "Temporary123",
                "encoded-old-password"
        )).thenReturn(true);

        when(passwordEncoder.encode("NewSecurePassword123"))
                .thenReturn("encoded-new-password");

        authenticationService.changeTemporaryPassword(1L, request);

        assertEquals("encoded-new-password", employee.getPassword());
        assertFalse(employee.isMustChangePassword());

        verify(passwordEncoder).encode("NewSecurePassword123");
    }

    @Test
    void shouldThrowExceptionWhenEmployeeDoesNotExistDuringPasswordChange() {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                "Temporary123",
                "NewSecurePassword123"
        );

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> authenticationService.changeTemporaryPassword(1L, request)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldThrowExceptionWhenPasswordChangeIsNotRequired() {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                "CurrentPassword123",
                "NewSecurePassword123"
        );

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        employee.setId(1L);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        assertThrows(
                PasswordChangeNotRequiredException.class,
                () -> authenticationService.changeTemporaryPassword(1L, request)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void shouldThrowExceptionWhenCurrentPasswordIsInvalid() {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                "WrongPassword123",
                "NewSecurePassword123"
        );

        Employee employee = new Employee(
                "Gustavo",
                "gustavo@email.com",
                "encoded-password",
                Role.EMPLOYEE,
                true
        );

        employee.setId(1L);
        employee.requirePasswordChange();

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(passwordEncoder.matches(
                "WrongPassword123",
                "encoded-password"
        )).thenReturn(false);

        assertThrows(
                CurrentPasswordInvalidException.class,
                () -> authenticationService.changeTemporaryPassword(1L, request)
        );

        verify(passwordEncoder, never()).encode(anyString());
    }
}