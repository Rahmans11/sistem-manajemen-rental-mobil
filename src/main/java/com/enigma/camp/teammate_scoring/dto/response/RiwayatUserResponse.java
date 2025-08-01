package com.enigma.camp.teammate_scoring.dto.response;

public record RiwayatUserResponse(
        String userId,
        String namaUser,
        String noTelp,
        MobilResponse mobil,
        PemesananResponse pemesanan,
        PembayaranResponse pembayaran
) {
}
