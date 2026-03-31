package com.finflow.authservice;

import com.finflow.authservice.dto.AuthDto;
import com.finflow.authservice.entity.User;
import com.finflow.authservice.repository.UserRepository;
import com.finflow.authservice.security.CustomUserDetailsService;
import com.finflow.authservice.security.JwtUtil;
import com.finflow.authservice.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private CustomUserDetailsService userDetailsService;

    @InjectMocks private AuthService authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .email("test@finflow.com")
                .password("encoded_pass")
                .firstName("John")
                .lastName("Doe")
                .phone("9876543210")
                .role(User.Role.APPLICANT)
                .enabled(true)
                .build();
    }

    @Test
    void signup_shouldCreateUserAndReturnToken() {
        AuthDto.SignupRequest request = new AuthDto.SignupRequest(
                "John", "Doe", "test@finflow.com", "password123", "9876543210", User.Role.APPLICANT);

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        UserDetails ud = new org.springframework.security.core.userdetails.User(
                "test@finflow.com", "encoded_pass",
                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_APPLICANT")));
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(ud);
        when(jwtUtil.generateToken(any(), anyLong(), anyString())).thenReturn("mock_token");

        AuthDto.AuthResponse response = authService.signup(request);

        assertNotNull(response);
        assertEquals("mock_token", response.getToken());
        assertEquals("test@finflow.com", response.getEmail());
        assertEquals("APPLICANT", response.getRole());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void signup_shouldThrowWhenEmailAlreadyExists() {
        AuthDto.SignupRequest request = new AuthDto.SignupRequest(
                "John", "Doe", "test@finflow.com", "password123", "9876543210", User.Role.APPLICANT);

        when(userRepository.existsByEmail("test@finflow.com")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> authService.signup(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldReturnTokenOnValidCredentials() {
        AuthDto.LoginRequest request = new AuthDto.LoginRequest("test@finflow.com", "password123");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(userRepository.findByEmail("test@finflow.com")).thenReturn(Optional.of(sampleUser));

        UserDetails ud = new org.springframework.security.core.userdetails.User(
                "test@finflow.com", "encoded_pass",
                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_APPLICANT")));
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(ud);
        when(jwtUtil.generateToken(any(), anyLong(), anyString())).thenReturn("mock_token");

        AuthDto.AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mock_token", response.getToken());
        assertEquals("Bearer", response.getTokenType());
    }

    @Test
    void login_shouldThrowWhenUserNotFound() {
        AuthDto.LoginRequest request = new AuthDto.LoginRequest("unknown@finflow.com", "pass");

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail("unknown@finflow.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> authService.login(request));
    }
}
