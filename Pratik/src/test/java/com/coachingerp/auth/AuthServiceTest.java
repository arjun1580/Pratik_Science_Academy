package com.coachingerp.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.coachingerp.auth.dto.AuthResponse;
import com.coachingerp.auth.dto.LoginRequest;
import com.coachingerp.entity.RefreshToken;
import com.coachingerp.entity.Role;
import com.coachingerp.entity.users;
import com.coachingerp.repository.RefreshTokenRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.security.JwtService;
import com.coachingerp.security.UserPrincipal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private UserRepository userRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(authenticationManager, jwtService, refreshTokenRepository, userRepository);
    }

    @Test
    void loginReturnsAccessAndRefreshToken() {
        UserPrincipal principal = new UserPrincipal(1L, "ATT-001", "encoded", Role.STUDENT, true);
        users user = new users();
        user.setUsername("ATT-001");
        // email removed
        user.setPassword("encoded");
        user.setRole(Role.STUDENT);
        user.setActive(true);

        when(authenticationManager.authenticate(any())).thenReturn(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(principal)).thenReturn("access");
        when(jwtService.generateRefreshToken(principal)).thenReturn("refresh");
        when(jwtService.extractExpiration("refresh")).thenReturn(Instant.now().plusSeconds(3600));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.login(new LoginRequest("ATT-001", "Password@123"));

        assertThat(response.accessToken()).isEqualTo("access");
        assertThat(response.refreshToken()).isEqualTo("refresh");
        assertThat(response.role()).isEqualTo(Role.STUDENT);
    }
}
