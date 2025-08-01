package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.request.UserRegisterRequest;
import com.enigma.camp.teammate_scoring.dto.request.UserUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.UserResponse;
import com.enigma.camp.teammate_scoring.dto.response.WebResponse;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.service.AuthService;
import com.enigma.camp.teammate_scoring.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final AuthService authService;

    // Registrasi User (tanpa auth)
    @PostMapping("/register")
    public ResponseEntity<WebResponse<UserResponse>> register(@Valid @RequestBody UserRegisterRequest request) {
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(WebResponse.success(response));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WebResponse<UserResponse>> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UserUpdateRequest request,
            Authentication authentication) {

        // Dapatkan ID user dari token
        String tokenUserId = ((User) authentication.getPrincipal()).getId();

        // Validasi kepemilikan
        if (!userId.equals(tokenUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot update other user's data");
        }

        UserResponse response = userService.updateUser(userId, request);
        return ResponseEntity.ok(WebResponse.success(response));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WebResponse<String>> deleteUser(
            @PathVariable String userId,
            Authentication authentication) {

        // Dapatkan ID user dari principal
        User currentUser = (User) authentication.getPrincipal();
        String currentUserId = currentUser.getId();

        // Validasi kepemilikan
        if (!userId.equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot delete other user's data");
        }

        userService.deleteUser(userId);
        return ResponseEntity.ok(WebResponse.success("User deleted successfully"));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<WebResponse<UserResponse>> getUserById(
            @PathVariable String userId,
            Authentication authentication) {

        UserResponse response = userService.getUserById(userId, authentication);
        return ResponseEntity.ok(WebResponse.success(response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WebResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> responses = userService.getAllUsers();
        return ResponseEntity.ok(WebResponse.success(responses));
    }
}
// note: program ini diupdate saat menambahkan fitur get user by id