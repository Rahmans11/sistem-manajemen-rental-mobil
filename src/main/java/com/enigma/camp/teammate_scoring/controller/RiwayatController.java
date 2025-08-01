package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.response.PagingResponse;
import com.enigma.camp.teammate_scoring.dto.response.RiwayatUserResponse;
import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import com.enigma.camp.teammate_scoring.service.RiwayatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/laporan-rental")
@RequiredArgsConstructor
public class RiwayatController {

    private final RiwayatService riwayatService;

    @GetMapping("/users/{userId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WebResponse<PagingResponse<RiwayatUserResponse>>> getRiwayatUserById(
            @PathVariable String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagingResponse<RiwayatUserResponse> data = riwayatService.getRiwayatByUser(userId, page, size);
        return ResponseEntity.ok(WebResponse.success(data));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<PagingResponse<RiwayatUserResponse>>> getAllRiwayat(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagingResponse<RiwayatUserResponse> data = riwayatService.getAllRiwayat(page, size);
        return ResponseEntity.ok(WebResponse.success(data));
    }
}
