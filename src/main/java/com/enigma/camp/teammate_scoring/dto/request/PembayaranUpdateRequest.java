package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record PembayaranUpdateRequest(
        @NotBlank String adminId,
        @NotBlank String pemesananId,
        @NotNull MetodePembayaran metodePembayaran,
        @Min(0) long nominalPembayaran,
        @NotNull @FutureOrPresent LocalDate tanggalRental
) {
}
