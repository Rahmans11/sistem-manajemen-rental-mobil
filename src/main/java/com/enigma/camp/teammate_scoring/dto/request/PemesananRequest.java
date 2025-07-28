package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PemesananRequest(
        @NotBlank String userId,
        @NotBlank String mobilId,
        @Min(1) int durasiHari,
        @NotNull StatusPemesanan status
) {
}
