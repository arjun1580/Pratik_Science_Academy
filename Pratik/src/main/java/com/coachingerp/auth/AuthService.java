package com.coachingerp.auth;

import com.coachingerp.auth.dto.AuthResponse;
import com.coachingerp.auth.dto.LoginRequest;
import com.coachingerp.auth.dto.LogoutRequest;
import com.coachingerp.auth.dto.TokenRefreshRequest;
import com.coachingerp.entity.RefreshToken;
import com.coachingerp.entity.users;
import com.coachingerp.exception.BusinessException;
import com.coachingerp.repository.RefreshTokenRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.security.JwtService;
import com.coachingerp.security.UserPrincipal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        users user = userRepository.findById(principal.getId()).orElseThrow();
        user.setLastLogin(LocalDateTime.now());

        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setExpiresAt(jwtService.extractExpiration(refreshToken).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
        refreshTokenRepository.save(refreshTokenEntity);

        return new AuthResponse(accessToken, refreshToken, "Bearer", user.getId(), user.getUsername(), user.getRole());
    }

    @Transactional
    public AuthResponse refresh(TokenRefreshRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException("Invalid refresh token"));
        if (storedToken.isRevoked() || storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Refresh token expired or revoked");
        }
        users user = storedToken.getUser();
        UserPrincipal principal = new UserPrincipal(user.getId(), user.getUsername(), user.getPassword(), user.getRole(), user.isActive());
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);
        storedToken.setRevoked(true);

        RefreshToken replacement = new RefreshToken();
        replacement.setToken(refreshToken);
        replacement.setUser(user);
        replacement.setExpiresAt(jwtService.extractExpiration(refreshToken).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
        refreshTokenRepository.save(replacement);
        return new AuthResponse(accessToken, refreshToken, "Bearer", user.getId(), user.getUsername(), user.getRole());
    }

    @Transactional
    public void logout(LogoutRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException("Invalid refresh token"));
        refreshToken.setRevoked(true);
    }
}
