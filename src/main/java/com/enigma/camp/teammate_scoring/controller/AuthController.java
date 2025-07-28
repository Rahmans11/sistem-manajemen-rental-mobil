package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.request.AuthRequest;
import com.enigma.camp.teammate_scoring.dto.response.AuthResponse;
import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import com.enigma.camp.teammate_scoring.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/admin/login")
    public ResponseEntity<WebResponse<AuthResponse>> loginAdmin(@Valid @RequestBody AuthRequest request) {
        AuthResponse response = authService.authenticateAdmin(request);
        return ResponseEntity.ok(WebResponse.success(response));
    }

    @PostMapping("/user/login")
    public ResponseEntity<WebResponse<AuthResponse>> loginUser(@Valid @RequestBody AuthRequest request) {
        AuthResponse response = authService.authenticateUser(request);
        return ResponseEntity.ok(WebResponse.success(response));
    }
}
