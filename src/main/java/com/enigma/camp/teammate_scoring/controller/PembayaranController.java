package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.request.PembayaranUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.entity.enumeration.MetodePembayaran;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.enigma.camp.teammate_scoring.dto.request.PembayaranRequest;
import com.enigma.camp.teammate_scoring.dto.response.PembayaranResponse;
import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import com.enigma.camp.teammate_scoring.service.PembayaranService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/pembayaran")
@RequiredArgsConstructor
public class PembayaranController {

    private final PembayaranService pembayaranService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<PembayaranResponse>> createPembayaran(
            @Valid @RequestBody PembayaranRequest request) {
        PembayaranResponse response = pembayaranService.createPembayaran(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(WebResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PembayaranResponse>> getAll() {
        return ResponseEntity.ok(pembayaranService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<WebResponse<PembayaranResponse>> getPembayaranById(@PathVariable String id) {
        PembayaranResponse response = pembayaranService.getPembayaranById(id);
        return ResponseEntity.ok(WebResponse.success(response));
    }

    // Filter Pembayaran By Metode Bayar (Admin Only)
    @GetMapping("/filter-by-metode")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<PagingResponse<PembayaranResponse>>> filterByMetode(
            @RequestParam(required = false) MetodePembayaran metode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(WebResponse.success(pembayaranService.filterPembayaranByMetodeBayar(metode, page, size)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<PembayaranResponse>> updatePembayaran(
            @PathVariable String id,
            @Valid @RequestBody PembayaranUpdateRequest request) {
        PembayaranResponse response = pembayaranService.updatePembayaran(id, request);
        return ResponseEntity.ok(WebResponse.success(response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<String>> deletePembayaran(@PathVariable String id) {
        pembayaranService.deletePembayaran(id);
        return ResponseEntity.ok(WebResponse.success("Pembayaran deleted successfully"));
    }
}
