package com.enigma.camp.teammate_scoring.service;

import java.time.LocalDate;
import java.util.List;

import com.enigma.camp.teammate_scoring.dto.request.PembayaranUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.dto.response.PemesananResponse;
import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.enigma.camp.teammate_scoring.dto.request.PembayaranRequest;
import com.enigma.camp.teammate_scoring.dto.response.PembayaranResponse;
import com.enigma.camp.teammate_scoring.entity.Admin;
import com.enigma.camp.teammate_scoring.entity.Pembayaran;
import com.enigma.camp.teammate_scoring.entity.Pemesanan;
import com.enigma.camp.teammate_scoring.repository.AdminRepository;
import com.enigma.camp.teammate_scoring.repository.PembayaranRepository;
import com.enigma.camp.teammate_scoring.repository.PemesananRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PembayaranService {

    private final PembayaranRepository pembayaranRepository;
    private final AdminRepository adminRepository;
    private final PemesananRepository pemesananRepository;

    // Admin Only
    public PembayaranResponse createPembayaran(PembayaranRequest request) {

        // Validasi admin exists
        Admin admin = adminRepository.findById(request.adminId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin Not Found"));

        // Validasi pemesanan exists
        Pemesanan pemesanan = pemesananRepository.findById(request.pemesananId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pemesanan Not Found"));

        // Validasi pemesanan belum memiliki pembayaran
        if (pembayaranRepository.findByPemesananId(request.pemesananId()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Pemesanan sudah memiliki pembayaran");
        }

        // Validasi status pemesanan harus SELESAI
        if (pemesanan.getStatus() != StatusPemesanan.selesai) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Pemesanan belum selesai, pembayaran tidak dapat diproses.");
        }

        // Validasi tanggalRental tidak null
        LocalDate tglRental = request.tanggalRental();

        // Hitung tanggalKembali berdasarkan durasiHari dari Pemesanan
        int durasiHari = pemesanan.getDurasiHari();
        LocalDate tglKembali = tglRental.plusDays(durasiHari);

        Pembayaran pembayaran = Pembayaran.builder()
                .admin(admin)
                .pemesanan(pemesanan)
                .metodePembayaran(request.metodePembayaran())
                .nominalPembayaran(pemesanan.getBiayaSewa())
                .tanggalRental(tglRental)
                .tanggalKembali(tglKembali)
                .build();

        pembayaranRepository.save(pembayaran);

        return mapToResponse(pembayaran);
    }

    //Get pembayaran by id (Admin Only)
    public PembayaranResponse getPembayaranById(String id) {
        Pembayaran pembayaran = pembayaranRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Pembayaran Not Found"));
        return mapToResponse(pembayaran);
    }

    //Get All pembayaran (Admin Only)
    public List<PembayaranResponse> getAll() {
        List<Pembayaran> list = pembayaranRepository.findAll(Sort.by("createdAt").descending());
        return list.stream().map(this::mapToResponse).toList();
    }

    //Update Pembayaran (Admin Only)
    public PembayaranResponse updatePembayaran(String id, PembayaranUpdateRequest request) {
        Pembayaran existingPembayaran = pembayaranRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Pembayaran Not Found"));

        // Validasi admin exists jika berbeda
        if (!existingPembayaran.getAdmin().getId().equals(request.adminId())) {
            Admin admin = adminRepository.findById(request.adminId())
                    .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Admin Not Found"));
            existingPembayaran.setAdmin(admin);
        }

        // Validasi pemesanan exists jika berbeda
        if (!existingPembayaran.getPemesanan().getId().equals(request.pemesananId())) {
            Pemesanan pemesanan = pemesananRepository.findById(request.pemesananId())
                    .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Pemesanan tidak ditemukan"));

            // Validasi pemesanan baru belum memiliki pembayaran lain
            pembayaranRepository.findByPemesananId(request.pemesananId())
                    .filter(p -> !p.getId().equals(id))
                    .ifPresent(p -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Pemesanan sudah memiliki pembayaran");
                    });

            existingPembayaran.setPemesanan(pemesanan);
            existingPembayaran.setNominalPembayaran(pemesanan.getBiayaSewa());
        }

        // Validasi Tanggal
        if (request.tanggalRental() != null) {
            LocalDate tanggalRentalBaru = request.tanggalRental();

            // Ambil durasiHari dari pemesanan terkait
            int durasiHari = existingPembayaran.getPemesanan().getDurasiHari();
            if (durasiHari <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Durasi hari harus lebih dari 0");
            }

            LocalDate tanggalKembaliBaru = tanggalRentalBaru.plusDays(durasiHari);

            existingPembayaran.setTanggalRental(tanggalRentalBaru);
            existingPembayaran.setTanggalKembali(tanggalKembaliBaru);
        }

        // Metode pembayaran (jika diisi)
        if (request.metodePembayaran() != null) {
            existingPembayaran.setMetodePembayaran(request.metodePembayaran());
        }

        Pembayaran updated = pembayaranRepository.save(existingPembayaran);
        return mapToResponse(updated);
    }

    //filter pembayaran by metode pembayaran
    public PagingResponse<PembayaranResponse> filterPembayaranByMetodeBayar(MetodePembayaran metode, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Pembayaran> result;

        if(metode != null){
            result = pembayaranRepository.findByMetodePembayaran(metode, pageable);
        }
        else{
            result = pembayaranRepository.findAll(pageable);
        }

        return new PagingResponse<>(
                result.getContent().stream().map(this::mapToResponse).toList(),
                result.getNumber(),
                result.getTotalPages(),
                result.getSize()
        );
    }

    public void deletePembayaran(String id) {
        Pembayaran pembayaran = pembayaranRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pembayaran not found"));
        pembayaranRepository.delete(pembayaran);
    }

    private PembayaranResponse mapToResponse(Pembayaran pembayaran) {
        return new PembayaranResponse(
                pembayaran.getId(),
                pembayaran.getAdmin().getId(),
                pembayaran.getPemesanan().getId(),
                pembayaran.getMetodePembayaran(),
                pembayaran.getNominalPembayaran(),
                pembayaran.getTanggalRental(),
                pembayaran.getTanggalKembali(),
                pembayaran.getCreatedAt(),
                pembayaran.getUpdatedAt()
        );
    }
}
