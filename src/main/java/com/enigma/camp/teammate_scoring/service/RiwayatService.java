package com.enigma.camp.teammate_scoring.service;

import com.enigma.camp.teammate_scoring.dto.response.*;
import com.enigma.camp.teammate_scoring.entity.Mobil;
import com.enigma.camp.teammate_scoring.entity.Pembayaran;
import com.enigma.camp.teammate_scoring.entity.Pemesanan;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.repository.MobilRepository;
import com.enigma.camp.teammate_scoring.repository.PembayaranRepository;
import com.enigma.camp.teammate_scoring.repository.PemesananRepository;
import com.enigma.camp.teammate_scoring.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RiwayatService {

    private final PemesananRepository pemesananRepository;
    private final PembayaranRepository pembayaranRepository;
    private final MobilRepository mobilRepository;
    private final UserRepository userRepository;

    // User: Lihat riwayat pribadi by Id
    public PagingResponse<RiwayatUserResponse> getRiwayatByUser(String userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Pemesanan> pemesananPage = pemesananRepository.findByUserId(userId, pageable);

        List<RiwayatUserResponse> result = pemesananPage.getContent().stream().map(pemesanan -> {
            // Cari pembayaran jika ada
            Pembayaran pembayaran = pembayaranRepository.findByPemesananId(pemesanan.getId()).orElse(null);

            // Cari mobil
            Mobil mobil = mobilRepository.findById(pemesanan.getMobil().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mobil Not Found"));

            // Cari user
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User Not Found"));

            PembayaranResponse response = null;
            if (pembayaran != null) {
                response = mapToPembayaranResponse(pembayaran);
            }

            return new RiwayatUserResponse(
                    user.getId(),
                    user.getNama(),
                    user.getNomorTelepon(),
                    mapToMobilResponse(mobil),
                    mapToPemesananResponse(pemesanan),
                    response
            );
        }).toList();

        return new PagingResponse<>(
                result,
                pemesananPage.getNumber(),
                pemesananPage.getTotalPages(),
                pemesananPage.getSize()
        );
    }

    // Admin: Lihat semua riwayat semua user
    public PagingResponse<RiwayatUserResponse> getAllRiwayat(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Pemesanan> pemesananPage = pemesananRepository.findAll(pageable);

        List<RiwayatUserResponse> result = pemesananPage.getContent().stream().map(pemesanan -> {
            Pembayaran pembayaran = pembayaranRepository.findByPemesananId(pemesanan.getId()).orElse(null);

            Mobil mobil = mobilRepository.findById(pemesanan.getMobil().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mobil Not Found"));

            User user = userRepository.findById(pemesanan.getUser().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User Not Found"));

            PembayaranResponse response = null;
            if (pembayaran != null) {
                response = mapToPembayaranResponse(pembayaran);
            }

            return new RiwayatUserResponse(
                    user.getId(),
                    user.getNama(),
                    user.getNomorTelepon(),
                    mapToMobilResponse(mobil),
                    mapToPemesananResponse(pemesanan),
                    response
            );
        }).toList();

        return new PagingResponse<>(
                result,
                pemesananPage.getNumber(),
                pemesananPage.getTotalPages(),
                pemesananPage.getSize()
        );
    }

    private MobilResponse mapToMobilResponse(Mobil m) {
        return new MobilResponse(
                m.getId(),
                m.getNama(),
                m.getPlatNomor(),
                m.getGambarMobil(),
                m.getTipeMobil(),
                m.getHargaSewa(),
                m.getStatus(),
                m.getCreatedAt(),
                m.getUpdatedAt()
        );
    }

    private PemesananResponse mapToPemesananResponse(Pemesanan pesan) {
        return new PemesananResponse(
                pesan.getId(),
                pesan.getUser().getId(),
                pesan.getMobil().getId(),
                pesan.getSim(),
                pesan.getDurasiHari(),
                pesan.getBiayaSewa(),
                pesan.getStatus(),
                pesan.getCreatedAt(),
                pesan.getUpdatedAt()
        );
    }

    private PembayaranResponse mapToPembayaranResponse(Pembayaran bayar) {
        return new PembayaranResponse(
                bayar.getId(),
                bayar.getAdmin().getId(),
                bayar.getPemesanan().getId(),
                bayar.getMetodePembayaran(),
                bayar.getNominalPembayaran(),
                bayar.getTanggalRental(),
                bayar.getTanggalKembali(),
                bayar.getCreatedAt(),
                bayar.getUpdatedAt()
        );
    }
}
