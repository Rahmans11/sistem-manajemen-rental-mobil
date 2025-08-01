package com.enigma.camp.teammate_scoring.dto.request;

import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.multipart.MultipartFile;

public record MobilUpdateRequest(
        @NotBlank
        String nama,

        @NotBlank
        String platNomor,

        @NotNull
        MultipartFile gambarMobil, // URL Cloudinary

        @NotNull
        TipeMobil tipeMobil,

        @Positive Long hargaSewa,

        @NotNull
        StatusMobil status
) {
}
