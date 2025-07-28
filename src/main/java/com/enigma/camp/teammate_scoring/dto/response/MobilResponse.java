package com.enigma.camp.teammate_scoring.dto.response;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;

import java.time.LocalDateTime;

public record MobilResponse(
        String id,
        String nama,
        String platNomor,
        String gambarMobil,
        TipeMobil tipeMobil,
        long hargaSewa,
        StatusMobil status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
