package com.enigma.camp.teammate_scoring.service;

import com.enigma.camp.teammate_scoring.dto.request.MobilRequest;
import com.enigma.camp.teammate_scoring.dto.request.MobilUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.MobilResponse;
import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.entity.Mobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import com.enigma.camp.teammate_scoring.repository.MobilRepository;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MobilService {

    private final MobilRepository mobilRepository;

    private final CloudinaryService cloudinaryService;

    public MobilResponse create (MobilRequest request) throws IOException {

        if (mobilRepository.findByPlatNomor(request.platNomor()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The license plate has already been used.");
        }

        String imgUrl = cloudinaryService.uploadFile(request.gambarMobil());

        Mobil mobil = Mobil.builder()
                .nama(request.nama())
                .platNomor(request.platNomor())
                .gambarMobil(imgUrl)
                .tipeMobil(request.tipeMobil())
                .hargaSewa(request.hargaSewa())
                .status(request.status())
                .build();

        mobil = mobilRepository.save(mobil);
        return toResponse(mobil);
    }

    //Get By id Mobil
    public MobilResponse getById(String id) {
        Mobil mobil = mobilRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mobil not found"));
        return toResponse(mobil);
    }

    //Ambil Semua data Mobil
    public List<MobilResponse> getAll() {
        List<Mobil> list = mobilRepository.findAll(Sort.by("createdAt").descending());
        return list.stream().map(this::toResponse).toList();
    }

    //Filtering by status dan tipe mobil
    public PagingResponse<MobilResponse> filterMobil(TipeMobil tipeMobil, StatusMobil status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Mobil> result;

        if (status != null && tipeMobil != null) {
            result = mobilRepository.findByStatusAndTipeMobil(status, tipeMobil, pageable);
        } else if (status != null) {
            result = mobilRepository.findByStatus(status, pageable);
        } else if (tipeMobil != null) {
            result = mobilRepository.findByTipeMobil(tipeMobil, pageable);
        } else {
            result = mobilRepository.findAll(pageable);
        }

        return new PagingResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getTotalPages(),
                result.getSize()
        );
    }

    //Update Mobil
    public MobilResponse updateMobil(String id, MobilUpdateRequest request) throws IOException {
        Mobil mobil = mobilRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mobil not found"));

        Optional<Mobil> mobilWithSamePlat = mobilRepository.findByPlatNomor(request.platNomor());
        if (mobilWithSamePlat.isPresent() && !mobilWithSamePlat.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The license plate has already been used.");
        }

        // Upload gambar baru jika ada, kalau tidak, pakai gambar lama
        String imgUrl = mobil.getGambarMobil();
        if (request.gambarMobil() != null && !request.gambarMobil().isEmpty()) {
            imgUrl = cloudinaryService.uploadFile(request.gambarMobil());
        }

        // Set field baru
        mobil.setNama(request.nama());
        mobil.setPlatNomor(request.platNomor());
        mobil.setGambarMobil(imgUrl);
        mobil.setTipeMobil(request.tipeMobil());
        mobil.setHargaSewa(request.hargaSewa());
        mobil.setStatus(request.status());

        mobilRepository.save(mobil);

        return toResponse(mobil);
    }

    //Delete Mobil
    public void deleteMobil(String id) {
        Mobil mobil = mobilRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mobil not found"));
        mobilRepository.delete(mobil);
    }

    private MobilResponse toResponse(Mobil mobil) {
        return new MobilResponse(
                mobil.getId(),
                mobil.getNama(),
                mobil.getPlatNomor(),
                mobil.getGambarMobil(),
                mobil.getTipeMobil(),
                mobil.getHargaSewa(),
                mobil.getStatus(),
                mobil.getCreatedAt(),
                mobil.getUpdatedAt()
        );
    }
}
