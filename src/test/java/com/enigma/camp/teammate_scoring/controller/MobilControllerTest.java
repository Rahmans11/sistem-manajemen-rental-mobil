package com.enigma.camp.teammate_scoring.controller;

import com.enigma.camp.teammate_scoring.dto.request.MobilRequest;
import com.enigma.camp.teammate_scoring.dto.request.MobilUpdateRequest;
import com.enigma.camp.teammate_scoring.dto.response.MobilResponse;
import com.enigma.camp.teammate_scoring.entity.enumeration.StatusMobil;
import com.enigma.camp.teammate_scoring.entity.enumeration.TipeMobil;
import com.enigma.camp.teammate_scoring.service.MobilService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.MockMvcBuilder.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;

@AutoConfigureMockMvc
@SpringBootTest
class MobilControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MobilService mobilService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private UUID id;
    private MobilResponse response;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        response = new MobilResponse(
                id.toString(),
                "Avanza",
                "B1234XYZ",
                "https://dummy.url/gambar.jpg",
                TipeMobil.kecil,
                500000L,
                StatusMobil.tersedia,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testCreateMobil() throws Exception {
        MockMultipartFile gambar = new MockMultipartFile("gambarMobil", "mobil.jpg", "image/jpeg", "dummy-image".getBytes());

        when(mobilService.create(any())).thenReturn(response);

        mockMvc.perform(multipart("/api/mobil")
                        .file(gambar)
                        .param("nama", "Avanza")
                        .param("platNomor", "B1234XYZ")
                        .param("tipeMobil", "KECIL")
                        .param("hargaSewa", "500000")
                        .param("status", "TERSEDIA")
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.nama").value("Avanza"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testUpdateMobil() throws Exception {
        UUID updateId = UUID.randomUUID();

        // Simulasi response setelah update berhasil
        MobilResponse updatedResponse = new MobilResponse(
                updateId.toString(),
                "Xenia", // nama berubah dari "Avanza"
                "B8888YYY", // plat berubah
                "https://dummy.url/xenia.jpg", // gambar baru
                TipeMobil.sedang, // tipe berubah
                400000L, // harga berubah
                StatusMobil.pending, // status berubah
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(mobilService.updateMobil(eq(updateId.toString()), any(MobilUpdateRequest.class)))
                .thenReturn(updatedResponse);

        MockMultipartFile newImage = new MockMultipartFile("gambarMobil", "xenia.jpg", "image/jpeg", "new-image".getBytes());

        mockMvc.perform(multipart("/api/mobil/{id}", updateId)
                        .file(newImage)
                        .with(request -> { // PATCH multipart jadi PUT
                            request.setMethod("PUT");
                            return request;
                        })
                        .param("nama", "Xenia")
                        .param("platNomor", "B8888YYY")
                        .param("tipeMobil", "SEDANG")
                        .param("hargaSewa", "400000")
                        .param("status", "PENDING")
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nama").value("Xenia"))
                .andExpect(jsonPath("$.data.platNomor").value("B8888YYY"))
                .andExpect(jsonPath("$.data.tipeMobil").value("SEDANG"))
                .andExpect(jsonPath("$.data.hargaSewa").value(400000))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.gambarMobil").value("https://dummy.url/xenia.jpg"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetAllMobil() throws Exception {
        List<MobilResponse> mobilList = List.of(response);

        when(mobilService.getAll()).thenReturn(mobilList);

        mockMvc.perform(get("/api/mobil")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nama").value("Avanza"))
                .andExpect(jsonPath("$[0].platNomor").value("B1234XYZ"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetMobilById() throws Exception {
        when(mobilService.getById(id.toString())).thenReturn(response);

        mockMvc.perform(get("/api/mobil/" + id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nama").value("Avanza"))
                .andExpect(jsonPath("$.data.platNomor").value("B1234XYZ"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteMobil() throws Exception {
        UUID deleteId = UUID.randomUUID();

        // Tidak perlu `when()` karena void (tidak return value)
        doNothing().when(mobilService).deleteMobil(deleteId.toString());

        mockMvc.perform(delete("/api/mobil/" + deleteId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Mobil deleted successfully"));
    }

}