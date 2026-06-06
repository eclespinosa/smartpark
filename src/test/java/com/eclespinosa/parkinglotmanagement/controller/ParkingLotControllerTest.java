package com.eclespinosa.parkinglotmanagement.controller;

import com.eclespinosa.parkinglotmanagement.dto.ParkingLotRequestDto;
import com.eclespinosa.parkinglotmanagement.security.JwtFilter;
import com.eclespinosa.parkinglotmanagement.service.ParkingLotService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@WebMvcTest(ParkingLotController.class)
@AutoConfigureMockMvc(addFilters = false)
class ParkingLotControllerTest {

    @MockitoBean
    private ParkingLotService parkingLotService;

    @MockitoBean
    private JwtFilter jwtFilter;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Nested
    @DisplayName("Parking lot registration")
    class ParkingLotRegistration {

        @Test
        @DisplayName("Should return Created status")
        void shouldReturnCreatedStatus() throws Exception {
            ParkingLotRequestDto parkingLotRequestDto = new ParkingLotRequestDto();
            parkingLotRequestDto.setLotId("5304dfad-fd28-404f-9793-f5181af8483b");
            parkingLotRequestDto.setLocation("Manila City");
            parkingLotRequestDto.setCapacity(100);
            parkingLotRequestDto.setOccupiedSpaces(0);
            parkingLotRequestDto.setCostPerMinute(new BigDecimal(20));

            mockMvc.perform(MockMvcRequestBuilders.post("/api/parking-lots")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(parkingLotRequestDto)))
                    .andExpect(MockMvcResultMatchers.status().isCreated());
        }

        @Test
        @DisplayName("Should return Bad Request for incomplete payload")
        void shouldReturnBadRequest() throws Exception {
            ParkingLotRequestDto parkingLotRequestDto = new ParkingLotRequestDto();
            parkingLotRequestDto.setLotId("5304dfad-fd28-404f-9793-f5181af8483b");
            parkingLotRequestDto.setCapacity(100);
            parkingLotRequestDto.setOccupiedSpaces(0);
            parkingLotRequestDto.setCostPerMinute(new BigDecimal(20));

            mockMvc.perform(MockMvcRequestBuilders.post("/api/parking-lots")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(parkingLotRequestDto)))
                    .andExpect(MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(jsonPath("$.fields.location").exists());
        }

        @Test
        @DisplayName("Should return Bad Request for failed validation")
        void shouldReturnBadRequestForFailedValidation() throws Exception {
            ParkingLotRequestDto parkingLotRequestDto = new ParkingLotRequestDto();
            parkingLotRequestDto.setLotId("5304dfad-fd28-404f-9793-f5181af8483bfdsafdsafdsafdsafdsafdsafdsafdsa");
            parkingLotRequestDto.setLocation("Manila City");
            parkingLotRequestDto.setCapacity(100);
            parkingLotRequestDto.setOccupiedSpaces(0);
            parkingLotRequestDto.setCostPerMinute(new BigDecimal(20));

            mockMvc.perform(MockMvcRequestBuilders.post("/api/parking-lots")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(parkingLotRequestDto)))
                    .andExpect(MockMvcResultMatchers.status().isBadRequest())
                    .andExpect(jsonPath("$.fields.lotId").exists());
        }
    }
}