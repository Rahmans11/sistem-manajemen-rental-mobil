package com.enigma.camp.teammate_scoring.service;

import com.enigma.camp.teammate_scoring.dto.request.PemesananRequest;
import com.enigma.camp.teammate_scoring.dto.request.PemesananUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.dto.response.PemesananResponse;
import com.enigma.camp.teammate_scoring.entity.Mobil;
import com.enigma.camp.teammate_scoring.entity.Pemesanan;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;
import com.enigma.camp.teammate_scoring.repository.MobilRepository;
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

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PemesananService {

    private final UserRepository userRepository;
    private final MobilRepository mobilRepository;
    private final PemesananRepository pemesananRepository;
    private final CloudinaryService cloudinaryService;

    //BUAT PEMESANAN
    public PemesananResponse create(PemesananRequest request) throws IOException {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User is not recognized"));

        Mobil mobil = mobilRepository.findById(request.mobilId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car is not recognized"));

        //Mengecek apakah mobil sedang pending atau tidak
        if(mobil.getStatus() == StatusMobil.pending) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This car is unavailable.");
        }

        String imgUrl = cloudinaryService.uploadFile(request.sim());

        Pemesanan pemesanan = Pemesanan.builder()
                .user(user)
                .mobil(mobil)
                .sim(imgUrl)
                .durasiHari(request.durasiHari())
                .biayaSewa(request.durasiHari() * mobil.getHargaSewa())
                .status(request.status())
                .build();

        pemesananRepository.save(pemesanan);
        return toPemesananResponse(pemesanan);
    }


    //UPDATE PEMESANAN YANG SUDAH ADA
    public PemesananResponse updatePemesanan(String id, PemesananUpdateRequest request) throws IOException {
        Pemesanan pemesanan = pemesananRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User is not recognized"));

        Mobil mobil = mobilRepository.findById(request.mobilId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car is not recognized"));

        // Upload gambar baru jika ada, kalau tidak, pakai gambar lama
        String urlSim = pemesanan.getSim();
        if (request.sim() != null && !request.sim().isEmpty()) {
            urlSim = cloudinaryService.uploadFile(request.sim());
        }

        pemesanan.setUser(user);
        pemesanan.setMobil(mobil);
        pemesanan.setSim(urlSim);
        pemesanan.setDurasiHari(request.durasiHari());
        pemesanan.setBiayaSewa(request.durasiHari() * mobil.getHargaSewa());
        pemesanan.setStatus(request.status());
        pemesananRepository.save(pemesanan);

        return toPemesananResponse(pemesanan);
    }


    //LIST SEMUA PEMESANAN YANG ADA (ADMIN ONLY)
    public List<PemesananResponse> getAll() {
        List<Pemesanan> list = pemesananRepository.findAll(Sort.by("createdAt").descending());
        return list.stream().map(this::toPemesananResponse).toList();
    }


    //GET PEMESANAN BY ID (Admin Only)
    public PemesananResponse getById(String id){
        Pemesanan pemesanan = pemesananRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        return toPemesananResponse(pemesanan);
    }

    //GET PEMESANAN BY ID (User Only)
    public PemesananResponse getByUserId(String userId){
        Pemesanan pemesanan = pemesananRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        return toPemesananResponse(pemesanan);
    }

    //LIST PEMESANAN BY Status
    public PagingResponse<PemesananResponse> filterPemesananByStatus(StatusPemesanan status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Pemesanan> result;

        if(status != null){
            result = pemesananRepository.findByStatus(status, pageable);
        }
        else{
            result = pemesananRepository.findAll(pageable);
        }

        return new PagingResponse<>(
                result.getContent().stream().map(this::toPemesananResponse).toList(),
                result.getNumber(),
                result.getTotalPages(),
                result.getSize()
        );
    }

    //DELETE PEMESANAN
    public void deletePemesanan(String id) {
        Pemesanan pemesanan = pemesananRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        pemesananRepository.delete(pemesanan);
    }


    private PemesananResponse toPemesananResponse(Pemesanan pemesanan) {
        return new PemesananResponse(
                pemesanan.getId(),
                pemesanan.getUser().getId(),
                pemesanan.getMobil().getId(),
                pemesanan.getSim(),
                pemesanan.getDurasiHari(),
                pemesanan.getBiayaSewa(),
                pemesanan.getStatus(),
                pemesanan.getCreatedAt(),
                pemesanan.getUpdatedAt()
        );
    }
}
