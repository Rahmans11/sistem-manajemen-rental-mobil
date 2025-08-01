package com.enigma.camp.teammate_scoring.service;

//import java.time.LocalDate;
//
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Service;
//import org.springframework.web.server.ResponseStatusException;
//
//import com.enigma.camp.teammate_scoring.dto.request.PembayaranRequest;
//import com.enigma.camp.teammate_scoring.dto.response.PembayaranResponse;
//import com.enigma.camp.teammate_scoring.entity.Admin;
//import com.enigma.camp.teammate_scoring.entity.Pembayaran;
//import com.enigma.camp.teammate_scoring.entity.Pemesanan;
//import com.enigma.camp.teammate_scoring.repository.AdminRepository;
//import com.enigma.camp.teammate_scoring.repository.PembayaranRepository;
//import com.enigma.camp.teammate_scoring.repository.PemesananRepository;
//
//import lombok.RequiredArgsConstructor;

//@Service
//@RequiredArgsConstructor
//public class PembayaranService {
//
//    private final PembayaranRepository pembayaranRepository;
//    private final AdminRepository adminRepository;
//    private final PemesananRepository pemesananRepository;
//
//    public PembayaranResponse createPembayaran(PembayaranRequest request) {
//        // Validasi admin exists
//        Admin admin = adminRepository.findById(request.adminId())
//                .orElseThrow(() -> new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "Admin tidak ditemukan"));
//
//        // Validasi pemesanan exists
//        Pemesanan pemesanan = pemesananRepository.findById(request.pemesananId())
//                .orElseThrow(() -> new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "Pemesanan tidak ditemukan"));
//
//        // Validasi pemesanan belum memiliki pembayaran
//        if (pembayaranRepository.findByPemesananId(request.pemesananId()).isPresent()) {
//            throw new ResponseStatusException(
//                    HttpStatus.CONFLICT, "Pemesanan sudah memiliki pembayaran");
//        }
//
//        // Validasi tanggal
//        if (request.tanggalKembali().isBefore(request.tanggalRental())
//                || request.tanggalKembali().isEqual(request.tanggalRental())) {
//            throw new ResponseStatusException(
//                    HttpStatus.BAD_REQUEST, "Tanggal kembali harus setelah tanggal rental");
//        }
//
//        Pembayaran pembayaran = Pembayaran.builder()
//                .admin(admin)
//                .pemesanan(pemesanan)
//                .simUrl(request.simUrl())
//                .metodePembayaran(request.metodePembayaran())
//                .nominalPembayaran(request.nominalPembayaran())
//                .tanggalRental(request.tanggalRental())
//                .tanggalKembali(request.tanggalKembali())
//                .build();
//
//        Pembayaran savedPembayaran = pembayaranRepository.save(pembayaran);
//        return mapToResponse(savedPembayaran);
//    }
//
//    public PembayaranResponse getPembayaranById(String id) {
//        Pembayaran pembayaran = pembayaranRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "Pembayaran tidak ditemukan"));
//        return mapToResponse(pembayaran);
//    }
//
//    public PembayaranResponse getPembayaranByPemesananId(String pemesananId) {
//        Pembayaran pembayaran = pembayaranRepository.findByPemesananId(pemesananId)
//                .orElseThrow(() -> new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "Pembayaran untuk pemesanan ini tidak ditemukan"));
//        return mapToResponse(pembayaran);
//    }
//
//    public Page<PembayaranResponse> getAllPembayaran(String adminId, LocalDate startDate,
//            LocalDate endDate, Pageable pageable) {
//        Page<Pembayaran> pembayaranPage;
//
//        if (adminId != null) {
//            pembayaranPage = pembayaranRepository.findByAdminId(adminId, pageable);
//        } else {
//            pembayaranPage = pembayaranRepository.findAll(pageable);
//        }
//
//        return pembayaranPage.map(this::mapToResponse);
//    }
//
//    public PembayaranResponse updatePembayaran(String id, PembayaranRequest request) {
//        Pembayaran existingPembayaran = pembayaranRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(
//                HttpStatus.NOT_FOUND, "Pembayaran tidak ditemukan"));
//
//        // Validasi admin exists jika berbeda
//        if (!existingPembayaran.getAdmin().getId().equals(request.adminId())) {
//            Admin admin = adminRepository.findById(request.adminId())
//                    .orElseThrow(() -> new ResponseStatusException(
//                    HttpStatus.NOT_FOUND, "Admin tidak ditemukan"));
//            existingPembayaran.setAdmin(admin);
//        }
//
//        // Validasi pemesanan exists jika berbeda
//        if (!existingPembayaran.getPemesanan().getId().equals(request.pemesananId())) {
//            Pemesanan pemesanan = pemesananRepository.findById(request.pemesananId())
//                    .orElseThrow(() -> new ResponseStatusException(
//                    HttpStatus.NOT_FOUND, "Pemesanan tidak ditemukan"));
//
//            // Validasi pemesanan baru belum memiliki pembayaran lain
//            pembayaranRepository.findByPemesananId(request.pemesananId())
//                    .filter(p -> !p.getId().equals(id))
//                    .ifPresent(p -> {
//                        throw new ResponseStatusException(
//                                HttpStatus.CONFLICT, "Pemesanan sudah memiliki pembayaran");
//                    });
//
//            existingPembayaran.setPemesanan(pemesanan);
//        }
//
//        // Validasi tanggal
//        if (request.tanggalKembali().isBefore(request.tanggalRental())
//                || request.tanggalKembali().isEqual(request.tanggalRental())) {
//            throw new ResponseStatusException(
//                    HttpStatus.BAD_REQUEST, "Tanggal kembali harus setelah tanggal rental");
//        }
//
//        existingPembayaran.setSimUrl(request.simUrl());
//        existingPembayaran.setMetodePembayaran(request.metodePembayaran());
//        existingPembayaran.setNominalPembayaran(request.nominalPembayaran());
//        existingPembayaran.setTanggalRental(request.tanggalRental());
//        existingPembayaran.setTanggalKembali(request.tanggalKembali());
//
//        Pembayaran updatedPembayaran = pembayaranRepository.save(existingPembayaran);
//        return mapToResponse(updatedPembayaran);
//    }
//
//    public void deletePembayaran(String id) {
//        if (!pembayaranRepository.existsById(id)) {
//            throw new ResponseStatusException(
//                    HttpStatus.NOT_FOUND, "Pembayaran tidak ditemukan");
//        }
//        pembayaranRepository.deleteById(id);
//    }
//
//    private PembayaranResponse mapToResponse(Pembayaran pembayaran) {
//        return new PembayaranResponse(
//                pembayaran.getId(),
//                pembayaran.getAdmin().getId(),
//                pembayaran.getPemesanan().getId(),
//                pembayaran.getSimUrl(),
//                pembayaran.getMetodePembayaran(),
//                pembayaran.getNominalPembayaran(),
//                pembayaran.getTanggalRental(),
//                pembayaran.getTanggalKembali(),
//                pembayaran.getCreatedAt(),
//                pembayaran.getUpdatedAt()
//        );
//    }
//}
