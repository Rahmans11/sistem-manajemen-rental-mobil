package com.enigma.camp.teammate_scoring.dto.response;

import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String username,
        String nama,
        String nomorTelepon,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
