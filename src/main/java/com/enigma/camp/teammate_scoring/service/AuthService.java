package com.enigma.camp.teammate_scoring.service;

import com.enigma.camp.teammate_scoring.dto.request.AuthRequest;
import com.enigma.camp.teammate_scoring.dto.response.AuthResponse;
import com.enigma.camp.teammate_scoring.entity.Admin;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.repository.AdminRepository;
import com.enigma.camp.teammate_scoring.repository.UserRepository;
import com.enigma.camp.teammate_scoring.security.JwtService;
import com.enigma.camp.teammate_scoring.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthResponse authenticateAdmin(AuthRequest request) {
        Admin admin = adminRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid credentials"
                ));

        if (!passwordEncoder.matches(request.password(), admin.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String token = jwtService.generateToken(admin); // Gunakan method yang benar
        return new AuthResponse(
                token,
                System.currentTimeMillis() + jwtService.getExpiration(),
                "ADMIN",
                admin.getId(),
                admin.getUsername()
        );
    }

    public AuthResponse authenticateUser(AuthRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid credentials"
                ));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String token = jwtService.generateToken(user); // Gunakan method yang benar
        return new AuthResponse(
                token,
                System.currentTimeMillis() + jwtService.getExpiration(),
                "USER",
                user.getId(),
                user.getUsername()
        );
    }
}
