package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MobilRequest(
        @NotBlank String nama,
        @NotBlank String platNomor,
        @NotBlank String gambarMobil, // URL Cloudinary (biasanya diterima dari service Cloudinary)
        @NotNull TipeMobil tipeMobil,
        @Min(0)
        @Positive long hargaSewa
        //set status mobil secara default menjadi tersedia ketika ditambahkan
) {
}
