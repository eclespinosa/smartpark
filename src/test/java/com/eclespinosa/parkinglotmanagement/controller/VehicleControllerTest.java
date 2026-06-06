package com.eclespinosa.parkinglotmanagement.controller;

import com.eclespinosa.parkinglotmanagement.dto.VehicleRequestDto;
import com.eclespinosa.parkinglotmanagement.repository.VehicleRepository;
import com.eclespinosa.parkinglotmanagement.security.JwtFilter;
import com.eclespinosa.parkinglotmanagement.service.VehicleService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(VehicleController.class)
@AutoConfigureMockMvc(addFilters = false)
class VehicleControllerTest {
    @MockitoBean
    private VehicleService vehicleService;

    @MockitoBean
    private JwtFilter jwtFilter;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return Created status")
    void shouldReturnCreatedStatus() throws Exception {
        VehicleRequestDto vehicleRequestDto = new VehicleRequestDto();
        vehicleRequestDto.setLicensePlate("ABC-123");
        vehicleRequestDto.setType("Car");
        vehicleRequestDto.setOwner("John Doe");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    @DisplayName("Should return Created status")
    void should() throws Exception {
        VehicleRequestDto vehicleRequestDto = new VehicleRequestDto();
        vehicleRequestDto.setLicensePlate("ABC-123");
        vehicleRequestDto.setType("Car");

        mockMvc.perform(MockMvcRequestBuilders.post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicleRequestDto)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(jsonPath("$.fields.owner").exists());
    }
}