package com.enigma.camp.teammate_scoring.dto.response;

import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PembayaranResponse(
        String id,
        String adminId,
        String pemesananId,
        String simUrl,
        MetodePembayaran metodePembayaran,
        long nominalPembayaran,
        LocalDate tanggalRental,
        LocalDate tanggalKembali,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
