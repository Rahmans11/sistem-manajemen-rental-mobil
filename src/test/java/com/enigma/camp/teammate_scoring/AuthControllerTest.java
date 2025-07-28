package com.enigma.camp.teammate_scoring;

import com.enigma.camp.teammate_scoring.entity.Admin;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.repository.AdminRepository;
import com.enigma.camp.teammate_scoring.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        // Kosongkan database dulu
        userRepository.deleteAll();
        adminRepository.deleteAll();

        // Setup admin test
        Admin admin = Admin.builder()
                .username("admin_test")
                .password(passwordEncoder.encode("admin123"))
                .nama("Admin Test")
                .nomorTelepon("08123456789")
                .build();
        adminRepository.save(admin);

        // Setup user test
        User user = User.builder()
                .username("user_test")
                .password(passwordEncoder.encode("user123"))
                .nama("User Test")
                .nomorTelepon("08123456780")
                .build();
        userRepository.save(user);
    }

    @Test
    void adminLoginSuccess() throws Exception {
        String requestBody = """
        {
            "username": "admin_test",
            "password": "admin123"
        }
        """;

        MvcResult result = mockMvc.perform(post("/api/auth/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("ADMIN"))
                .andReturn();

        PrettyPrintJson.printResponse(result, "POST /api/auth/admin/login", 200);
    }

    @Test
    void userLoginSuccess() throws Exception {
        String requestBody = """
        {
            "username": "user_test",
            "password": "user123"
        }
        """;

        MvcResult result = mockMvc.perform(post("/api/auth/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andReturn();

        PrettyPrintJson.printResponse(result, "POST /api/auth/user/login", 200);
    }

    @Test
    void loginFailedInvalidCredentials() throws Exception {
        String requestBody = """
        {
            "username": "admin_test",
            "password": "wrong_password"
        }
        """;

        MvcResult result = mockMvc.perform(post("/api/auth/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("401 UNAUTHORIZED"))
                .andReturn();

        PrettyPrintJson.printResponse(result, "POST /api/auth/admin/login (Failed)", 401);
    }
}
