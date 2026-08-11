package com.coachingerp.auth.dto;

import com.coachingerp.entity.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String username,
        Role role
) {
}
