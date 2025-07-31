package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public record PemesananUpdateRequest(
        @NotBlank String userId,
        @NotBlank String mobilId,
        @NotNull MultipartFile sim,
        @Min(1) int durasiHari,
        @NotNull StatusPemesanan status
) {

}
