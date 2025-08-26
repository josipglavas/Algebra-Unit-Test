package hr.java.web.helloworld.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import hr.java.web.helloworld.dto.AuthRequestDTO;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HardwareControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String accessToken;

    @BeforeAll
    void loginAndGetToken() throws Exception {
        AuthRequestDTO req = new AuthRequestDTO();
        req.setUsername("user");
        req.setPassword("user");

        String json = objectMapper.writeValueAsString(req);

        String response = mockMvc.perform(post("/auth/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        this.accessToken = objectMapper.readTree(response).get("accessToken").asText();
    }

    @Test
    void testGetAll() throws Exception {
        mockMvc.perform(get("/api/hardware")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").isNumber());
    }

    @Test
    void testGetByCode() throws Exception {
        mockMvc.perform(get("/api/hardware/HW001")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("HW001"));
    }

    @Test
    void testSaveHardware() throws Exception {
        var hw = new hr.java.web.helloworld.service.HardwareService.HardwareDTO();
        hw.setCode("HW777");
        hw.setName("Test HW");
        hw.setDescription("Integration test HW");
        hw.setPrice(1.23);

        mockMvc.perform(post("/api/hardware")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hw)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("HW777"));
    }

    @Test
    void testUpdateHardware() throws Exception {
        var hw = new hr.java.web.helloworld.service.HardwareService.HardwareDTO();
        hw.setName("Updated HW");
        hw.setDescription("Updated");
        hw.setPrice(9.99);

        mockMvc.perform(put("/api/hardware/HW001")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hw)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated HW"));
    }

    @Test
    void testDeleteHardware() throws Exception {
        mockMvc.perform(delete("/api/hardware/HW002")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());
    }
}
