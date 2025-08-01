package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record PembayaranRequest(
        @NotBlank String adminId,
        @NotBlank String pemesananId,
        @NotNull MetodePembayaran metodePembayaran,
        @Min(0) Long nominalPembayaran,
        @NotNull
        @FutureOrPresent LocalDate tanggalRental,
        @NotNull
        @Future LocalDate tanggalKembali
) {
}
