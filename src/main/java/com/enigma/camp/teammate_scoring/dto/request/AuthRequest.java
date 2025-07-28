package com.enigma.camp.teammate_scoring.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank
        String username,

        @NotBlank
        String password
) {
}
