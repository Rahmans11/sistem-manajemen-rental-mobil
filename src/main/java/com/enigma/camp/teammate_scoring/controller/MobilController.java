package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.request.MobilRequest;
import com.enigma.camp.teammate_scoring.dto.request.MobilUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.MobilResponse;
import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import com.enigma.camp.teammate_scoring.service.MobilService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/mobil")
@RequiredArgsConstructor
public class MobilController {

    private final MobilService mobilService;

    // create admin only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<MobilResponse>> createMobil(
            @Valid @ModelAttribute MobilRequest request) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(WebResponse.success(mobilService.create(request)));
    }

    // update admin only
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<MobilResponse>> updateMobil(
            @PathVariable String id,
            @Valid @ModelAttribute MobilUpdateRequest request) throws IOException {
        return ResponseEntity.ok(WebResponse.success(mobilService.updateMobil(id, request)));
    }


    // get all user dan admin
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<MobilResponse>> getAll() {
        return ResponseEntity.ok(mobilService.getAll());
    }

    // get by id admin dan user
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<WebResponse<MobilResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(WebResponse.success(mobilService.getById(id)));
    }

    // filter admin dan user
    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<WebResponse<PagingResponse<MobilResponse>>> filterMobil(
            @RequestParam(required = false) TipeMobil tipeMobil,
            @RequestParam(required = false) StatusMobil status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(WebResponse.success(mobilService.filterMobil(tipeMobil,status, page, size)));
    }

    // delete admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<String>> deleteMobil(@PathVariable String id) {
        mobilService.deleteMobil(id);
        return ResponseEntity.ok(WebResponse.success("Mobil deleted successfully"));
    }

}

