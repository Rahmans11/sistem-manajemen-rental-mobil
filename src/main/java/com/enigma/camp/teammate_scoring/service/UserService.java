package com.enigma.camp.teammate_scoring.service;

import com.enigma.camp.teammate_scoring.dto.request.UserRegisterRequest;
import com.enigma.camp.teammate_scoring.dto.request.UserUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.UserResponse;
import com.enigma.camp.teammate_scoring.entity.Admin;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.exception.BusinessException;
import com.enigma.camp.teammate_scoring.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Registrasi User (tanpa auth)
    public UserResponse register(UserRegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already exists");
        }

        if (userRepository.existsByNomorTelepon(request.nomorTelepon())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number already registered");
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .nama(request.nama())
                .nomorTelepon(request.nomorTelepon())
                .build();

        userRepository.save(user);
        return toUserResponse(user);
    }

    public UserResponse updateUser(String userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (request.username() != null && !request.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.username())) {
                throw new BusinessException("DUPLICATE_USERNAME", "Username already exists");
            }
            user.setUsername(request.username());
        }

        if (request.password() != null) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        userRepository.save(user);
        return toUserResponse(user);
    }

    public void deleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        userRepository.delete(user);
    }

    public UserResponse getUserById(String userId, Authentication authentication) {
        // Dapatkan role dan ID dari principal
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

        String currentUserId;
        Object principal = authentication.getPrincipal();

        if (principal instanceof Admin) {
            currentUserId = ((Admin) principal).getId();
        } else if (principal instanceof User) {
            currentUserId = ((User) principal).getId();
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid principal type");
        }

        // Validasi akses
        if (!isAdmin && !userId.equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot access other user's data");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return toUserResponse(user);
    }

    // Get All Users (hanya admin)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .toList();
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNama(),
                user.getNomorTelepon(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
// note: program ini diupdate saat menambahkan fitur get user by id