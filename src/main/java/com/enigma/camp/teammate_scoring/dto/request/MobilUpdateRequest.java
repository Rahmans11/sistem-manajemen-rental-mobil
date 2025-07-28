package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;

public record MobilUpdateRequest(
        String nama,            // Opsional
        String platNomor,       // Opsional
        String gambarMobil,     // Opsional
        TipeMobil tipeMobil,   // Opsional
        Long hargaSewa,        // Opsional
        StatusMobil status     // Opsional (bisa di-set jadi PENDING)
) {
}
