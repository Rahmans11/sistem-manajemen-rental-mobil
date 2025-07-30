package com.enigma.camp.teammate_scoring;

import com.enigma.camp.teammate_scoring.config.AuditingConfig;
import com.enigma.camp.teammate_scoring.entity.Admin;
import com.enigma.camp.teammate_scoring.entity.User;
import com.enigma.camp.teammate_scoring.repository.AdminRepository;
import com.enigma.camp.teammate_scoring.repository.UserRepository;
import com.enigma.camp.teammate_scoring.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;


@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuditingConfig.class)
public class UserControllerTest {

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

    @Autowired
    private JwtService jwtService;

    private String adminToken;
    private String userToken;
    private String userId;
    private String getTokenForUser;

    @BeforeEach
    void setUp() throws Exception {
        // Kosongkan database dulu
        userRepository.deleteAll();
        adminRepository.deleteAll();

        // Setup admin test dengan password encoded
        Admin admin = Admin.builder()
                .username("admin_test")
                .password(passwordEncoder.encode("admin123")) // Pastikan encode
                .nama("Admin Test")
                .nomorTelepon("08123456789")
                .build();
        adminRepository.save(admin); // Pastikan tersimpan

        // Setup user test
        User user = User.builder()
                .username("existing_user")
                .password(passwordEncoder.encode("user123")) // Pastikan encode
                .nama("Existing User")
                .nomorTelepon("08123456780")
                .build();
        userRepository.save(user); // Pastikan tersimpan
        userId = user.getId();
        // Get admin token
        String adminLoginBody = """
        {
            "username": "admin_test",
            "password": "admin123"
        }
        """;

        MvcResult adminLoginResult = mockMvc.perform(post("/api/auth/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLoginBody))
                .andReturn();

        String adminResponse = adminLoginResult.getResponse().getContentAsString();
        adminToken = objectMapper.readTree(adminResponse).path("data").path("token").asText();

        // Get user token
        String userLoginBody = """
        {
            "username": "existing_user",
            "password": "user123"
        }
        """;

        MvcResult userLoginResult = mockMvc.perform(post("/api/auth/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userLoginBody))
                .andReturn();

        String userResponse = userLoginResult.getResponse().getContentAsString();
        userToken = objectMapper.readTree(userResponse).path("data").path("token").asText();
    }

    @Test
    void registerUserSuccess() throws Exception {
        String requestBody = """
        {
            "username": "new_user",
            "password": "newpass123",
            "nama": "New User",
            "nomorTelepon": "08987654321"
        }
        """;

        MvcResult result = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.username").value("new_user"))
                .andExpect(jsonPath("$.data.nama").value("New User"))
                .andReturn();

        PrettyPrintJson.printResponse(result, "POST /api/users/register", 201);
    }

    @Test
    void registerUserFailedDuplicateUsername() throws Exception {
        String requestBody = """
        {
            "username": "existing_user",
            "password": "newpass123",
            "nama": "New User",
            "nomorTelepon": "08987654321"
        }
        """;

        MvcResult result = mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("400 BAD_REQUEST"))
                .andReturn();

        PrettyPrintJson.printResponse(result, "POST /api/users/register (Duplicate Username)", 400);
    }

    @Test
    void updateUserSuccess() throws Exception {
        // Setup user test
        User user = User.builder()
                .username("user_test")
                .password(passwordEncoder.encode("user123"))
                .nama("User Test")
                .nomorTelepon("08123456780")
                .build();
        userRepository.save(user);

        // Get user token
        String userLoginBody = """
        {
            "username": "user_test",
            "password": "user123"
        }
        """;

        MvcResult userLoginResult = mockMvc.perform(post("/api/auth/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userLoginBody))
                .andReturn();

        String userResponse = userLoginResult.getResponse().getContentAsString();
        userToken = objectMapper.readTree(userResponse).path("data").path("token").asText();

        String requestBody = """
        {
            "username": "updated_user",
            "password": "updated123",
            "nomorTelepon": "08112233445"
        }
        """;

        String authUserId = objectMapper.readTree(userResponse)
                .path("data")
                .path("id")
                .asText();

        MvcResult result = mockMvc.perform(put("/api/users/" + authUserId)
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andReturn();

        PrettyPrintJson.printResponse(result, "PUT /api/users/" + userId, 200);
    }

    @Test
    void updateUserFailedUnauthorized() throws Exception {
        String requestBody = """
        {
            "username": "updated_user",
            "password": "updated123"
        }
        """;

        // Get the ID of the existing user
        User existingUser = userRepository.findByUsername("existing_user").orElseThrow();
        String userId = existingUser.getId();

        MvcResult result = mockMvc.perform(put("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken) // Admin trying to update user
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isForbidden())
                .andReturn();

        PrettyPrintJson.printResponse(result, "PUT /api/users/" + userId + " (Unauthorized)", 403);
    }

    @Test
    @Transactional
    void deleteUserSuccess() throws Exception {
        // 1. Setup test user
        User testUser = User.builder()
                .username("test_user")
                .password(passwordEncoder.encode("password123"))
                .nama("Test User")
                .nomorTelepon("08123456789")
                .build();
        userRepository.saveAndFlush(testUser);

        // 2. Login to get token
        String loginRequestBody = """
    {
        "username": "test_user",
        "password": "password123"
    }
    """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequestBody))
                .andExpect(status().isOk())
                .andReturn();

        // 3. Extract token and user ID
        String loginResponse = loginResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).path("data").path("token").asText();
        String userId = objectMapper.readTree(loginResponse).path("data").path("id").asText();

        // 4. Execute delete request
        mockMvc.perform(delete("/api/users/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").value("User deleted successfully"));

        // 5. Verify user is deleted
        assertFalse(userRepository.existsById(userId));
    }

    @Test
    void deleteUser_UnauthorizedWithoutToken() throws Exception {
        // Setup
        User user = userRepository.save(User.builder()
                .username("test_user")
                .password(passwordEncoder.encode("password123"))
                .build());
        // Test
        mockMvc.perform(delete("/api/users/" + user.getId()))
                .andExpect(status().isUnauthorized());
    }



    @Test
    void getAllUsersSuccess() throws Exception {
        // Setup user test
        User user1 = User.builder()
                .username("user_test1")
                .password(passwordEncoder.encode("user123"))
                .nama("User Test1")
                .nomorTelepon("08123456781")
                .build();
        userRepository.save(user1);

        // Setup user test
        User user2 = User.builder()
                .username("user_test2")
                .password(passwordEncoder.encode("user321"))
                .nama("User Test2")
                .nomorTelepon("08123456782")
                .build();
        userRepository.save(user2);

        // Setup admin test dengan password encoded
        Admin admin = Admin.builder()
                .username("admin_test1")
                .password(passwordEncoder.encode("admin321")) // Pastikan encode
                .nama("Admin Test1")
                .nomorTelepon("08123456789")
                .build();
        adminRepository.save(admin);

        // Get admin token
        String adminLoginBody = """
        {
            "username": "admin_test1",
            "password": "admin321"
        }
        """;

        MvcResult adminLoginResult = mockMvc.perform(post("/api/auth/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLoginBody))
                .andReturn();

        String adminResponse = adminLoginResult.getResponse().getContentAsString();
        adminToken = objectMapper.readTree(adminResponse).path("data").path("token").asText();

        MvcResult result = mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(3)) // Only the existing user
                .andReturn();

        PrettyPrintJson.printResponse(result, "GET /api/users", 200);
    }

    @Test
    void getUserById_Success_AsOwner() throws Exception {
        // 1. Setup test user
        User testUser = User.builder()
                .username("test_user")
                .password(passwordEncoder.encode("password123"))
                .nama("Test User")
                .nomorTelepon("08123456789")
                .build();
        User savedUser = userRepository.saveAndFlush(testUser);
        String userId = savedUser.getId(); // Dapatkan ID dari user yang baru dibuat

        // 2. Login to get token
        String loginRequestBody = """
        {
            "username": "test_user",
            "password": "password123"
        }
        """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequestBody))
                .andExpect(status().isOk())
                .andReturn();

        // 3. Extract token
        String loginResponse = loginResult.getResponse().getContentAsString();
        String token = objectMapper.readTree(loginResponse).path("data").path("token").asText();

        // 4. Test endpoint dengan ID yang benar
        MvcResult result = mockMvc.perform(get("/api/users/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userId)) // Verifikasi ID response
                .andReturn();

        PrettyPrintJson.printResponse(result, "GET /api/users/" + userId + " (as owner)", 200);
    }

    @Test
    void getUserById_Success_AsAdmin() throws Exception {
        // 1. Setup test user
        User testUser = User.builder()
                .username("test_user")
                .password(passwordEncoder.encode("password123"))
                .nama("Test User")
                .nomorTelepon("08123456789")
                .build();
        User savedUser = userRepository.saveAndFlush(testUser);
        String userId = savedUser.getId();

        // 2. Setup admin
        Admin admin = Admin.builder()
                .username("test_admin")
                .password(passwordEncoder.encode("admin123"))
                .nama("Admin Test")
                .nomorTelepon("08123456777")
                .build();
        adminRepository.saveAndFlush(admin);

        // 3. Login admin to get token
        String adminLoginBody = """
    {
        "username": "test_admin",
        "password": "admin123"
    }
    """;

        MvcResult adminLoginResult = mockMvc.perform(post("/api/auth/admin/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(adminLoginBody))
                .andExpect(status().isOk())
                .andReturn();

        // 4. Extract admin token
        String adminToken = objectMapper.readTree(adminLoginResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // 5. Test endpoint sebagai admin
        MvcResult result = mockMvc.perform(get("/api/users/" + userId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userId))
                .andReturn();

        PrettyPrintJson.printResponse(result, "GET /api/users/" + userId + " (as admin)", 200);
    }

    @Test
    void getUserById_Forbidden_AsOtherUser() throws Exception {
        // 1. Setup user1
        User user1 = User.builder()
                .username("user1")
                .password(passwordEncoder.encode("password1"))
                .nama("User 1")
                .nomorTelepon("08111111111")
                .build();
        User savedUser1 = userRepository.saveAndFlush(user1);

        // 2. Setup user2
        User user2 = User.builder()
                .username("user2")
                .password(passwordEncoder.encode("password2"))
                .nama("User 2")
                .nomorTelepon("08222222222")
                .build();
        User savedUser2 = userRepository.saveAndFlush(user2);

        // 3. Login as user1
        String user1LoginBody = """
    {
        "username": "user1",
        "password": "password1"
    }
    """;

        MvcResult user1LoginResult = mockMvc.perform(post("/api/auth/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(user1LoginBody))
                .andExpect(status().isOk())
                .andReturn();

        // 4. Extract user1 token
        String user1Token = objectMapper.readTree(user1LoginResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // 5. Try to access user2's data
        MvcResult result = mockMvc.perform(get("/api/users/" + savedUser2.getId())
                        .header("Authorization", "Bearer " + user1Token))
                .andExpect(status().isForbidden())
                .andReturn();

        PrettyPrintJson.printResponse(result, "GET /api/users/" + savedUser2.getId() + " (as other user)", 403);
    }

    @Test
    void getAllUsersFailedForRegularUser() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden())
                .andReturn();

        PrettyPrintJson.printResponse(result, "GET /api/users (Forbidden for regular user)", 403);
    }
}
// note: program ini diupdate saat menambahkan fitur get user by id