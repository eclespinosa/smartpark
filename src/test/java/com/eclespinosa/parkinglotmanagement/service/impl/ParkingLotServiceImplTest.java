package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.CheckInOutRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.CheckoutResponseDto;
import com.eclespinosa.parkinglotmanagement.dto.ParkingLotRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLot;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import com.eclespinosa.parkinglotmanagement.enums.VehicleType;
import com.eclespinosa.parkinglotmanagement.exception.EntityNotFoundException;
import com.eclespinosa.parkinglotmanagement.exception.LotIdAlreadyExistsException;
import com.eclespinosa.parkinglotmanagement.mapper.ParkingLotMapper;
import com.eclespinosa.parkinglotmanagement.repository.ParkingLogRepository;
import com.eclespinosa.parkinglotmanagement.repository.ParkingLotRepository;
import com.eclespinosa.parkinglotmanagement.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ParkingLotServiceImpl Unit Tests")
class ParkingLotServiceImplTest {

    @Mock
    private ParkingLotRepository parkingLotRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingLogRepository parkingLogRepository;

    @InjectMocks
    private ParkingLotServiceImpl parkingLotService;

    private ParkingLotRequestDto parkingLotRequestDto;
    private CheckInOutRequestDto checkInOutRequestDto;
    private ParkingLot parkingLot;
    private Vehicle vehicle;
    private ParkingLog parkingLog;

    @BeforeEach
    void setUp() {
        this.parkingLotRequestDto = new ParkingLotRequestDto();
        this.parkingLotRequestDto.setLotId("5304dfad-fd28-404f-9793-f5181af8483b");
        this.parkingLotRequestDto.setLocation("Manila City");
        this.parkingLotRequestDto.setCapacity(100);
        this.parkingLotRequestDto.setOccupiedSpaces(0);
        this.parkingLotRequestDto.setCostPerMinute(new BigDecimal(20));

        this.checkInOutRequestDto = new CheckInOutRequestDto();
        this.checkInOutRequestDto.setParkingLotId("5304dfad-fd28-404f-9793-f5181af8483b");
        this.checkInOutRequestDto.setLicensePlate("ABC-123");

        this.parkingLot = ParkingLotMapper.ParkingLotDtoToParkingLot(parkingLotRequestDto);
        this.vehicle = new Vehicle();
        this.vehicle.setLicensePlate("ABC-123");
        this.vehicle.setType(VehicleType.CAR);
        this.vehicle.setOwner("John Doe");

        this.parkingLog = new ParkingLog();
        this.parkingLog.setParkingLot(parkingLot);
        this.parkingLog.setVehicle(vehicle);
        this.parkingLog.setCheckInTime(Instant.now().minus(5, ChronoUnit.MINUTES));
    }

    @Nested
    @DisplayName("Parking Lot Registration")
    class RegisterParkingLotTests {
        @Test
        @DisplayName("Should register parking lot when lotId, location, capacity, occupiedSpaces, and costPerMinute are valid")
        void shouldRegisterParkingLotSuccessfully() {
            // given
            when(parkingLotRepository.existsById(parkingLotRequestDto.getLotId()))
                    .thenReturn(Boolean.FALSE);
            when(parkingLotRepository.save(parkingLot)).thenReturn(parkingLot);

            // when
            final ResponseDto response = parkingLotService.registerParkingLot(parkingLotRequestDto);


            // then
            assertNotNull(response);
            assertEquals("Parking Lot registered successfully.", response.getMessage());
            verify(parkingLotRepository, times(1)).existsById(parkingLotRequestDto.getLotId());
            verify(parkingLotRepository, times(1)).save(parkingLot);
        }

        @Test
        @DisplayName("Should throw exception when parking lot with same lot id already exists on the table")
        void shouldThrowExceptionWhenParkingLotWithSameLotIdAlreadyExists() {
            when(parkingLotRepository.existsById(parkingLotRequestDto.getLotId()))
                    .thenReturn(Boolean.TRUE);

            final LotIdAlreadyExistsException exception = assertThrows(
                    LotIdAlreadyExistsException.class,
                    () -> parkingLotService.registerParkingLot(parkingLotRequestDto)
            );

            assertEquals("Parking Lot with lotId: " + parkingLotRequestDto.getLotId() + " Already Registered.", exception.getMessage());
            verify(parkingLotRepository, times(1)).existsById(parkingLotRequestDto.getLotId());
            verify(parkingLotRepository, never()).save(parkingLot);
        }
    }

    @Nested
    @DisplayName("Vehicle Check-in")
    class CheckInParkingLotTests {

        @Test
        @DisplayName("Should check-in vehicle to the parking lot when vehicle and parking lot exists, and parking lot has enough space")
        void shouldCheckInParkingLotSuccessfully() {
            final Integer occupiedSpaces = parkingLot.getOccupiedSpaces();
            when(parkingLotRepository.findById(checkInOutRequestDto.getParkingLotId()))
                    .thenReturn(Optional.of(parkingLot));
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.of(vehicle));

            final ResponseDto responseDto = parkingLotService.checkInVehicle(checkInOutRequestDto);

            assertNotNull(responseDto);
            assertEquals("Vehicle checked-in successfully.", responseDto.getMessage());
            verify(parkingLotRepository, times(1)).findById(checkInOutRequestDto.getParkingLotId());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(vehicleRepository, times(1)).countParkedVehicles(checkInOutRequestDto.getParkingLotId());
            verify(parkingLogRepository, times(1)).save(any(ParkingLog.class));
            verify(parkingLotRepository, times(1)).save(parkingLot);
            verify(vehicleRepository, times(1)).save(vehicle);
            assertEquals(occupiedSpaces + 1, parkingLot.getOccupiedSpaces());
            assertEquals(parkingLot, vehicle.getParkingLot());
        }

        @Test
        @DisplayName("Should throw exception when parking lot id does not exists")
        void shouldThrowExceptionWhenParkingLotIdDoesNotExists() {
            when(parkingLotRepository.findById(checkInOutRequestDto.getParkingLotId()))
                    .thenReturn(Optional.empty());

            final EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                    () -> parkingLotService.checkInVehicle(checkInOutRequestDto));

            assertEquals("Parking Lot not found.", exception.getMessage());
            verify(parkingLotRepository, times(1)).findById(checkInOutRequestDto.getParkingLotId());
            verify(vehicleRepository, never()).findById(checkInOutRequestDto.getLicensePlate());
            verify(vehicleRepository, times(0)).countParkedVehicles(checkInOutRequestDto.getParkingLotId());
            verify(parkingLogRepository, never()).save(any(ParkingLog.class));
            verify(parkingLotRepository, never()).save(parkingLot);
            verify(vehicleRepository, never()).save(vehicle);
        }

        @Test
        @DisplayName("Should throw exception when vehicle does not exists")
        void shouldThrowExceptionWhenVehicleDoesNotExists() {
            when(parkingLotRepository.findById(checkInOutRequestDto.getParkingLotId()))
                    .thenReturn(Optional.of(parkingLot));
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.empty());


            final EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                    () -> parkingLotService.checkInVehicle(checkInOutRequestDto));

            assertEquals("Vehicle not found.", exception.getMessage());
            verify(parkingLotRepository, times(1)).findById(checkInOutRequestDto.getParkingLotId());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(vehicleRepository, times(0)).countParkedVehicles(checkInOutRequestDto.getParkingLotId());
            verify(parkingLogRepository, times(0)).save(any(ParkingLog.class));
            verify(parkingLotRepository, times(0)).save(parkingLot);
            verify(vehicleRepository, times(0)).save(vehicle);
        }

        @Test
        @DisplayName("Should throw exception when vehicle is already checked-in")
        void shouldThrowExceptionWhenVehicleIsAlreadyCheckedIn() {
            vehicle.setParkingLot(new ParkingLot());
            when(parkingLotRepository.findById(checkInOutRequestDto.getParkingLotId()))
                    .thenReturn(Optional.of(parkingLot));
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.of(vehicle));

            final IllegalStateException exception = assertThrows(IllegalStateException.class,
                    () -> parkingLotService.checkInVehicle(checkInOutRequestDto));

            assertEquals("Vehicle is already checked in.", exception.getMessage());
            verify(parkingLotRepository, times(1)).findById(checkInOutRequestDto.getParkingLotId());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(vehicleRepository, times(0)).countParkedVehicles(checkInOutRequestDto.getParkingLotId());
            verify(parkingLogRepository, never()).save(any(ParkingLog.class));
            verify(parkingLotRepository, never()).save(parkingLot);
            verify(vehicleRepository, never()).save(vehicle);
        }

        @Test
        @DisplayName("Should throw an exception when parking lot is already in maximum capacity")
        void shouldThrowExceptionWhenParkingLotIsAlreadyInMaximumCapacity() {
            parkingLot.setOccupiedSpaces(100);
            when(parkingLotRepository.findById(checkInOutRequestDto.getParkingLotId()))
                    .thenReturn(Optional.of(parkingLot));
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.of(vehicle));
            when(vehicleRepository.countParkedVehicles(checkInOutRequestDto.getParkingLotId()))
                    .thenReturn(100);

            final IllegalStateException exception = assertThrows(IllegalStateException.class,
                    () -> parkingLotService.checkInVehicle(checkInOutRequestDto));

            assertEquals("Vehicle capacity exceeded.", exception.getMessage());
            verify(parkingLotRepository, times(1)).findById(checkInOutRequestDto.getParkingLotId());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(vehicleRepository, times(1)).countParkedVehicles(checkInOutRequestDto.getParkingLotId());
            verify(parkingLogRepository, never()).save(any(ParkingLog.class));
            verify(parkingLotRepository, never()).save(parkingLot);
            verify(vehicleRepository, never()).save(vehicle);
        }
    }

    @Nested
    @DisplayName("Vehicle Check-out")
    class VehicleCheckout {
        @Test
        @DisplayName("Should check-out successfully when vehicle exists and checked-in")
        void shouldCheckOutSuccessfullyWhenVehicleExistsAndCheckedIn() {
            vehicle.setParkingLot(parkingLot);
            parkingLot.setOccupiedSpaces(1);
            Integer occupiedSpaces = parkingLot.getOccupiedSpaces();
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.of(vehicle));
            when(parkingLogRepository.findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate()))
                    .thenReturn(Optional.of(parkingLog));

            final CheckoutResponseDto response = parkingLotService.checkOutVehicle(checkInOutRequestDto);
            assertNotNull(response);
            assertEquals("Vehicle checked-out successfully!", response.getMessage());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(parkingLogRepository, times(1)).findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate());
            verify(parkingLogRepository, times(1)).save(parkingLog);
            verify(vehicleRepository, times(1)).save(vehicle);
            verify(parkingLotRepository, times(1)).save(parkingLot);
            assertNotNull(parkingLog.getCheckOutTime());
            assertNull(vehicle.getParkingLot());
            assertEquals(occupiedSpaces - 1, parkingLot.getOccupiedSpaces());
        }

        @Test
        @DisplayName("Should throw exception when vehicle does not exists")
        void shouldThrowExceptionWhenVehicleDoesNotExists() {
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.empty());

            final EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                    () -> parkingLotService.checkOutVehicle(checkInOutRequestDto));

            assertEquals("Vehicle not found.", exception.getMessage());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(parkingLogRepository, never()).findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate());
            verify(parkingLogRepository, never()).save(parkingLog);
            verify(vehicleRepository, never()).save(vehicle);
            verify(parkingLotRepository, never()).save(parkingLot);
        }

        @Test
        @DisplayName("Should throw exception when vehicle is not checked-in")
        void shouldThrowExceptionWhenVehicleIsNotCheckedIn() {
            when(vehicleRepository.findById(checkInOutRequestDto.getLicensePlate()))
                    .thenReturn(Optional.of(vehicle));

            final EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                    () -> parkingLotService.checkOutVehicle(checkInOutRequestDto));

            assertEquals("Vehicle is not checked-in.", exception.getMessage());
            verify(vehicleRepository, times(1)).findById(checkInOutRequestDto.getLicensePlate());
            verify(parkingLogRepository, never()).findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate());
            verify(parkingLogRepository, never()).save(parkingLog);
            verify(vehicleRepository, never()).save(vehicle);
            verify(parkingLotRepository, never()).save(parkingLot);
        }
    }
}