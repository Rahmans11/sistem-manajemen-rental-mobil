package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.request.PemesananRequest;
import com.enigma.camp.teammate_scoring.dto.request.PemesananUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.dto.response.PemesananResponse;
import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusPemesanan;
import com.enigma.camp.teammate_scoring.service.PemesananService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/pemesanan_rental")
@RequiredArgsConstructor
public class PemesananController {

    private final PemesananService pemesananService;

    // Create Pemesanan (User Only)
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WebResponse<PemesananResponse>> createPemesanan(
            @Valid @ModelAttribute PemesananRequest request) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(WebResponse.success(pemesananService.create(request)));
    }

    // Update Pemesanan (User only)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WebResponse<PemesananResponse>> updatePemesanan(
            @PathVariable String id,
            @Valid @ModelAttribute PemesananUpdateRequest request) throws IOException {
        return ResponseEntity.ok(WebResponse.success(pemesananService.updatePemesanan(id, request)));
    }


    // Get All Pemesanan (admin only)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PemesananResponse>> getAll() {
        return ResponseEntity.ok(pemesananService.getAll());
    }

    // Get Pemesanan By Id (Admin Only)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<PemesananResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(WebResponse.success(pemesananService.getById(id)));
    }

    // Get Pemesanan by UserId (User Only)
    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WebResponse<PemesananResponse>> getByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(WebResponse.success(pemesananService.getByUserId(userId)));
    }

    // Filter Pemesanan By Status (Admin Only)
    @GetMapping("/filter-by-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<PagingResponse<PemesananResponse>>> filterByStatus(
            @RequestParam(required = false) StatusPemesanan status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(WebResponse.success(pemesananService.filterPemesananByStatus(status, page, size)));
    }

    // Delete (admin only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<String>> deletePemesanan(@PathVariable String id) {
        pemesananService.deletePemesanan(id);
        return ResponseEntity.ok(WebResponse.success("Transaction deleted successfully"));
    }
}
