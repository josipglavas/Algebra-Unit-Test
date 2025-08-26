package hr.java.web.helloworld.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import hr.java.web.helloworld.service.HardwareService;
import hr.java.web.helloworld.service.HardwareService.HardwareDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import hr.java.web.helloworld.filter.JwtAuthFilter;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HardwareController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
@WithMockUser(roles = "USER")
class HardwareControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HardwareService hardwareService;

    // Mock the JWT filter bean so the web slice doesn't try to construct the real one
    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private ObjectMapper objectMapper;

    private HardwareDTO hardwareDTO1;
    private HardwareDTO hardwareDTO2;
    private List<HardwareDTO> hardwareList;

    @BeforeEach
    void setUp() {
        hardwareDTO1 = new HardwareDTO();
        hardwareDTO1.setId(1L);
        hardwareDTO1.setCode("HW001");
        hardwareDTO1.setName("Intel Core i7");
        hardwareDTO1.setDescription("High-performance processor");
        hardwareDTO1.setPrice(399.99);

        hardwareDTO2 = new HardwareDTO();
        hardwareDTO2.setId(2L);
        hardwareDTO2.setCode("HW002");
        hardwareDTO2.setName("NVIDIA RTX 4080");
        hardwareDTO2.setDescription("Graphics card");
        hardwareDTO2.setPrice(1199.99);

        hardwareList = Arrays.asList(hardwareDTO1, hardwareDTO2);
    }

    @Test
    void testGetAll() throws Exception {
        when(hardwareService.getAllHardware()).thenReturn(hardwareList);

        mockMvc.perform(get("/api/hardware"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].code").value("HW001"))
                .andExpect(jsonPath("$[1].code").value("HW002"));

        verify(hardwareService, times(1)).getAllHardware();
    }

    @Test
    void testGetByCode_Found() throws Exception {
        when(hardwareService.getByCode("HW001")).thenReturn(Optional.of(hardwareDTO1));

        mockMvc.perform(get("/api/hardware/HW001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("HW001"))
                .andExpect(jsonPath("$.name").value("Intel Core i7"));

        verify(hardwareService, times(1)).getByCode("HW001");
    }

    @Test
    void testGetByCode_NotFound() throws Exception {
        when(hardwareService.getByCode("HW999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/hardware/HW999"))
                .andExpect(status().isInternalServerError());

        verify(hardwareService, times(1)).getByCode("HW999");
    }

    @Test
    void testSave_Success() throws Exception {
        HardwareDTO newHardware = new HardwareDTO();
        newHardware.setCode("HW003");
        newHardware.setName("Samsung SSD");
        newHardware.setDescription("NVMe SSD");
        newHardware.setPrice(149.99);

        HardwareDTO savedHardware = new HardwareDTO();
        savedHardware.setId(3L);
        savedHardware.setCode("HW003");
        savedHardware.setName("Samsung SSD");
        savedHardware.setDescription("NVMe SSD");
        savedHardware.setPrice(149.99);

        when(hardwareService.save(any(HardwareDTO.class))).thenReturn(savedHardware);

        mockMvc.perform(post("/api/hardware")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newHardware)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3L))
                .andExpect(jsonPath("$.code").value("HW003"));

        verify(hardwareService, times(1)).save(any(HardwareDTO.class));
    }

    @Test
    void testSave_Conflict() throws Exception {
        HardwareDTO duplicateHardware = new HardwareDTO();
        duplicateHardware.setCode("HW001");
        duplicateHardware.setName("Duplicate Hardware");

        when(hardwareService.save(any(HardwareDTO.class)))
                .thenThrow(new RuntimeException("Hardware with code HW001 already exists"));

        mockMvc.perform(post("/api/hardware")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateHardware)))
                .andExpect(status().isConflict());

        verify(hardwareService, times(1)).save(any(HardwareDTO.class));
    }

    @Test
    void testUpdate_Success() throws Exception {
        HardwareDTO updatedHardware = new HardwareDTO();
        updatedHardware.setId(1L);
        updatedHardware.setCode("HW001");
        updatedHardware.setName("Updated Intel Core i7");
        updatedHardware.setDescription("Updated processor");
        updatedHardware.setPrice(449.99);

        when(hardwareService.update(eq("HW001"), any(HardwareDTO.class))).thenReturn(updatedHardware);

        mockMvc.perform(put("/api/hardware/HW001")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedHardware)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Intel Core i7"))
                .andExpect(jsonPath("$.price").value(449.99));

        verify(hardwareService, times(1)).update(eq("HW001"), any(HardwareDTO.class));
    }

    @Test
    void testUpdate_NotFound() throws Exception {
        HardwareDTO updatedHardware = new HardwareDTO();
        updatedHardware.setCode("HW999");
        updatedHardware.setName("Non-existent Hardware");

        when(hardwareService.update(eq("HW999"), any(HardwareDTO.class)))
                .thenThrow(new RuntimeException("Hardware with code HW999 not found"));

        mockMvc.perform(put("/api/hardware/HW999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedHardware)))
                .andExpect(status().isNotFound());

        verify(hardwareService, times(1)).update(eq("HW999"), any(HardwareDTO.class));
    }

    @Test
    void testDelete() throws Exception {
        doNothing().when(hardwareService).delete("HW001");

        mockMvc.perform(delete("/api/hardware/HW001").with(csrf()))
                .andExpect(status().isNoContent());

        verify(hardwareService, times(1)).delete("HW001");
    }
}