package com.enigma.camp.teammate_scoring.dto.response;

public record AuthResponse(
        String token,
        Long expiredAt,
        String role,
        String id,
        String username
) {
}
