package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.*;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLot;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import com.eclespinosa.parkinglotmanagement.exception.EntityNotFoundException;
import com.eclespinosa.parkinglotmanagement.exception.LotIdAlreadyExistsException;
import com.eclespinosa.parkinglotmanagement.repository.ParkingLogRepository;
import com.eclespinosa.parkinglotmanagement.repository.ParkingLotRepository;
import com.eclespinosa.parkinglotmanagement.repository.VehicleRepository;
import com.eclespinosa.parkinglotmanagement.service.ParkingLotService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class ParkingLotServiceImpl implements ParkingLotService {

    private final ParkingLotRepository parkingLotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingLogRepository parkingLogRepository;

    @Autowired
    public ParkingLotServiceImpl(ParkingLotRepository parkingLotRepository,
                                 VehicleRepository vehicleRepository,
                                 ParkingLogRepository parkingLogRepository) {
        this.parkingLotRepository = parkingLotRepository;
        this.vehicleRepository = vehicleRepository;
        this.parkingLogRepository = parkingLogRepository;
    }

    @Override
    public ResponseDto registerParkingLot(ParkingLotRequestDto parkingLotRequestDto) {
        if (parkingLotRepository.existsById(parkingLotRequestDto.getLotId())) {
            throw new LotIdAlreadyExistsException("LotId already exists.");
        }

        ParkingLot parkingLot = ParkingLotDtoToParkingLot(parkingLotRequestDto);
        parkingLotRepository.save(parkingLot);
        return new ResponseDto("Parking Lot registered successfully.");
    }

    @Override
    @Transactional
    public ResponseDto checkInVehicle(CheckInOutRequestDto checkInOutRequestDto) {
        ParkingLot parkingLot = parkingLotRepository.findById(checkInOutRequestDto.getParkingLotId())
                .orElseThrow(() -> new EntityNotFoundException("Parking Lot not found."));
        Vehicle vehicle = vehicleRepository.findById(checkInOutRequestDto.getLicensePlate())
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found."));

        if (vehicle.getParkingLot() != null) {
            throw new IllegalStateException("Vehicle is already checked in.");
        }

        Integer current = vehicleRepository.countParkedVehicles(parkingLot.getLotId());
        if (current >= parkingLot.getCapacity()) {
            throw new IllegalStateException("Vehicle capacity exceeded.");
        }

        Instant checkInTime = Instant.now();
        ParkingLog log = new ParkingLog(parkingLot, vehicle, checkInTime);
        vehicle.setParkingLot(parkingLot);
        parkingLot.setOccupiedSpaces(current + 1);
        parkingLogRepository.save(log);
        vehicleRepository.save(vehicle);
        return new ResponseDto("Parking Log registered successfully.");
    }

    @Override
    @Transactional
    public CheckoutResponseDto checkOutVehicle(CheckInOutRequestDto checkInOutRequestDto) {
        Vehicle vehicle = vehicleRepository.findById(checkInOutRequestDto.getLicensePlate())
                .orElseThrow(() -> new EntityNotFoundException("Vehicle not found."));
        ParkingLot parkingLot = vehicle.getParkingLot();
        if (parkingLot == null) {
            throw new EntityNotFoundException("Vehicle is not checked in.");
        }

        ParkingLog log = parkingLogRepository.findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate())
                .orElseThrow(() -> new EntityNotFoundException("Parking Log not found."));
        log.setCheckOutTime(Instant.now());
        Integer occupiedSpaces = Integer.max(parkingLot.getOccupiedSpaces() - 1, 0);
        parkingLot.setOccupiedSpaces(occupiedSpaces);
        vehicle.setParkingLot(null);
        vehicleRepository.save(vehicle);
        parkingLotRepository.save(parkingLot);

        ParkingCost cost = calculateParkingCost(parkingLot, log.getCheckInTime(), log.getCheckOutTime());
        return CheckoutResponseDto.builder()
                .message("Vehicle checked-out successfully!")
                .durationInMinutes(cost.duration)
                .costPerMinute(cost.costPerMinute)
                .totalCost(cost.totalCost)
                .build();
    }

    @Override
    public PageDto<ParkingLotStatusDto> getParkingLotStatus(Pageable pageable) {
        Page<ParkingLot> parkingLots = parkingLotRepository.findAll(pageable);
        List<ParkingLotStatusDto> parkingLotStatus = parkingLots
                .getContent()
                .stream()
                .map(this::mapper)
                .toList();

        return PageDto
                .<ParkingLotStatusDto>builder()
                .content(parkingLotStatus)
                .page(parkingLots.getPageable().getPageNumber())
                .size(parkingLots.getPageable().getPageSize())
                .totalElements(parkingLots.getTotalElements())
                .totalPages(parkingLots.getTotalPages())
                .build();
    }

    @Override
    public ParkingLotStatusDto getParkingLotStatus(String parkingLotId) {
        ParkingLot parkingLot = parkingLotRepository.findById(parkingLotId).orElseThrow(
                () -> new EntityNotFoundException("Parking Lot not found.")
        );
        return mapper(parkingLot);
    }

    @Override
    @Transactional
    public PageDto<VehicleDto> getParkedVehicles(String parkingLotId, Pageable pageable) {
        ParkingLot parkingLot = parkingLotRepository.findById(parkingLotId).orElseThrow(
                () -> new EntityNotFoundException("Parking Lot not found.")
        );
        Page<Vehicle> vehiclesPage = vehicleRepository.findByParkingLot_LotId(parkingLot.getLotId(), pageable);
        List<VehicleDto> vehicles = vehiclesPage.getContent()
                .stream()
                .map(vehicle -> VehicleDto.builder()
                        .licensePlate(vehicle.getLicensePlate())
                        .vehicleType(vehicle.getType())
                        .owner(vehicle.getOwner())
                        .build())
                .toList();

        return PageDto
                .<VehicleDto>builder()
                .content(vehicles)
                .otherDetails(mapper(parkingLot))
                .page(vehiclesPage.getPageable().getPageNumber())
                .size(vehiclesPage.getPageable().getPageSize())
                .totalElements(vehiclesPage.getTotalElements())
                .totalPages(vehiclesPage.getTotalPages())
                .build();
}

    @Override
    @Transactional
    public void autoCheckOut(ParkingLog parkingLog) {
        ParkingLot parkingLot = parkingLog.getParkingLot();
        Vehicle vehicle = parkingLog.getVehicle();
        parkingLog.setCheckOutTime(Instant.now());
        Integer occupiedSpaces = Integer.max(parkingLot.getOccupiedSpaces() - 1, 0);
        parkingLot.setOccupiedSpaces(occupiedSpaces);
        vehicle.setParkingLot(null);
        parkingLotRepository.save(parkingLot);
        vehicleRepository.save(vehicle);
        parkingLogRepository.save(parkingLog);
    }

    private ParkingLotStatusDto mapper(ParkingLot parkingLot) {
        return ParkingLotStatusDto.builder()
                .lotId(parkingLot.getLotId())
                .location(parkingLot.getLocation())
                .capacity(parkingLot.getCapacity())
                .currentOccupancy(parkingLot.getOccupiedSpaces())
                .available(parkingLot.getOccupiedSpaces() < parkingLot.getCapacity())
                .build();
    }

    private ParkingCost calculateParkingCost(ParkingLot parkingLot, Instant checkInTime, Instant checkOutTime) {
        Duration duration = Duration.between(checkInTime, checkOutTime);
        BigDecimal durationInMinutes = BigDecimal.valueOf(duration.toSeconds() / 60);
        BigDecimal totalCost = parkingLot.getCostPerMinute().multiply(durationInMinutes);
        return new ParkingCost(parkingLot.getCostPerMinute(), durationInMinutes, totalCost);
    }

    public static ParkingLot ParkingLotDtoToParkingLot(ParkingLotRequestDto dto) {
        ParkingLot parkingLot = new ParkingLot();
        parkingLot.setLotId(dto.getLotId());
        parkingLot.setLocation(dto.getLocation());
        parkingLot.setCapacity(dto.getCapacity());
        parkingLot.setOccupiedSpaces(dto.getOccupiedSpaces());
        parkingLot.setCostPerMinute(dto.getCostPerMinute());
        return parkingLot;
    }

    private record ParkingCost(BigDecimal costPerMinute,
                               BigDecimal duration,
                               BigDecimal totalCost) {
    }
}
