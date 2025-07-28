package com.enigma.camp.teammate_scoring.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String nama,
        @NotBlank
        @Size(min = 10, max = 15)
        @Pattern(regexp = "^[0-9]+$")
        String nomorTelepon
) {
}
