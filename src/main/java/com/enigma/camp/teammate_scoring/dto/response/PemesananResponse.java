package com.enigma.camp.teammate_scoring.dto.response;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;

import java.time.LocalDateTime;

public record PemesananResponse(
        String id,
        String userId,
        String mobilId,
        int durasiHari,
        long biayaSewa,
        StatusPemesanan status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}
