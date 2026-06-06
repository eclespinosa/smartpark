package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;
import com.eclespinosa.parkinglotmanagement.dto.VehicleRequestDto;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import com.eclespinosa.parkinglotmanagement.exception.VehicleAlreadyExistsException;
import com.eclespinosa.parkinglotmanagement.mapper.VehicleMapper;
import com.eclespinosa.parkinglotmanagement.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ParkingLotServiceImpl Unit Tests")
class VehicleServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private VehicleRequestDto vehicleRequestDto;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        vehicleRequestDto = new VehicleRequestDto();
        this.vehicleRequestDto.setLicensePlate("ABC-123");
        this.vehicleRequestDto.setType("Car");
        this.vehicleRequestDto.setOwner("John Doe");

        vehicle = VehicleMapper.vehicleToEntity(vehicleRequestDto);
    }

    @Test
    @DisplayName("Should be able to register vehicle when license plate does not exists in db")
    void shouldRegisterVehicleWhenLicensePlateDoesNotExists() {
        when(vehicleRepository.existsById(vehicleRequestDto.getLicensePlate()))
                .thenReturn(Boolean.FALSE);

        final ResponseDto responseDto = vehicleService.registerVehicle(vehicleRequestDto);

        assertNotNull(responseDto);
        assertEquals("Vehicle registered successfully.", responseDto.getMessage());
        verify(vehicleRepository, times(1)).existsById(vehicleRequestDto.getLicensePlate());
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Should throw exception when license plate is already registered")
    void shouldThrowExceptionWhenLicensePlateIsAlreadyRegistered() {
        when(vehicleRepository.existsById(vehicleRequestDto.getLicensePlate()))
                .thenReturn(Boolean.TRUE);


        final VehicleAlreadyExistsException exception = assertThrows(VehicleAlreadyExistsException.class,
                () -> vehicleService.registerVehicle(vehicleRequestDto));

        assertEquals("Vehicle already exists.", exception.getMessage());
        verify(vehicleRepository, times(1)).existsById(vehicleRequestDto.getLicensePlate());
        verify(vehicleRepository, times(0)).save(any(Vehicle.class));
    }
}