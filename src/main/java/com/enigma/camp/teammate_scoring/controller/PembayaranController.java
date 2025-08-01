package com.enigma.camp.teammate_scoring.controller;

//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.domain.Sort;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.DeleteMapping;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.PutMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.enigma.camp.teammate_scoring.dto.request.PembayaranRequest;
//import com.enigma.camp.teammate_scoring.dto.response.PembayaranResponse;
//import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
//import com.enigma.camp.teammate_scoring.service.PembayaranService;
//
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;

//@RestController
//@RequestMapping("/api/pembayaran")
//@RequiredArgsConstructor
//public class PembayaranController {
//
//    private final PembayaranService pembayaranService;
//
//    @PostMapping
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<WebResponse<PembayaranResponse>> createPembayaran(
//            @Valid @RequestBody PembayaranRequest request) {
//        PembayaranResponse response = pembayaranService.createPembayaran(request);
//        return ResponseEntity.status(HttpStatus.CREATED).body(WebResponse.success(response));
//    }
//
//    @GetMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
//    public ResponseEntity<WebResponse<PembayaranResponse>> getPembayaranById(@PathVariable String id) {
//        PembayaranResponse response = pembayaranService.getPembayaranById(id);
//        return ResponseEntity.ok(WebResponse.success(response));
//    }
//
//    @GetMapping("/pemesanan/{pemesananId}")
//    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
//    public ResponseEntity<WebResponse<PembayaranResponse>> getPembayaranByPemesananId(
//            @PathVariable String pemesananId) {
//        PembayaranResponse response = pembayaranService.getPembayaranByPemesananId(pemesananId);
//        return ResponseEntity.ok(WebResponse.success(response));
//    }
//
//    @GetMapping
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<WebResponse<Page<PembayaranResponse>>> getAllPembayaran(
//            @RequestParam(required = false) String adminId,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "createdAt") String sortBy,
//            @RequestParam(defaultValue = "desc") String sortDir) {
//
//        Sort sort = sortDir.equalsIgnoreCase("desc")
//                ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
//        Pageable pageable = PageRequest.of(page, size, sort);
//
//        Page<PembayaranResponse> response = pembayaranService.getAllPembayaran(
//                adminId, null, null, pageable);
//        return ResponseEntity.ok(WebResponse.success(response));
//    }
//
//    @PutMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<WebResponse<PembayaranResponse>> updatePembayaran(
//            @PathVariable String id,
//            @Valid @RequestBody PembayaranRequest request) {
//        PembayaranResponse response = pembayaranService.updatePembayaran(id, request);
//        return ResponseEntity.ok(WebResponse.success(response));
//    }
//
//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<WebResponse<String>> deletePembayaran(@PathVariable String id) {
//        pembayaranService.deletePembayaran(id);
//        return ResponseEntity.ok(WebResponse.success("Pembayaran deleted successfully"));
//    }
//}
