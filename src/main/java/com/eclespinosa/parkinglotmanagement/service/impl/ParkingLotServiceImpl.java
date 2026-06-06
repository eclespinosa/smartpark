package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.*;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLot;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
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
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
public class ParkingLotServiceImpl implements ParkingLotService {

    private final TaskScheduler taskScheduler;
    private final ParkingLotRepository parkingLotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingLogRepository parkingLogRepository;
    private final Map<String, ScheduledFuture<?>> scheduledAutoCheckOuts = new ConcurrentHashMap<>();

    @Autowired
    public ParkingLotServiceImpl(TaskScheduler taskScheduler,
                                 ParkingLotRepository parkingLotRepository,
                                 VehicleRepository vehicleRepository,
                                 ParkingLogRepository parkingLogRepository) {
        this.taskScheduler = taskScheduler;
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
    public ResponseDto checkInVehicle(CheckInRequestDto checkInRequestDto) {
        ParkingLot parkingLot = parkingLotRepository.findById(checkInRequestDto.getParkingLotId())
                .orElseThrow(() -> new RuntimeException("Parking Lot not found."));
        Vehicle vehicle = vehicleRepository.findById(checkInRequestDto.getLicensePlate())
                .orElseThrow(() -> new RuntimeException("Vehicle not found."));

        if (vehicle.getParkingLot() != null) {
            throw new RuntimeException("Vehicle is already checked in.");
        }

        Integer current = vehicleRepository.countParkedVehicles(parkingLot.getLotId());
        if (current >= parkingLot.getCapacity()) {
            throw new RuntimeException("Vehicle capacity exceeded.");
        }

        Instant checkInTime = Instant.now();
        ParkingLog log = new ParkingLog(parkingLot, vehicle, checkInTime);
        vehicle.setParkingLot(parkingLot);
        parkingLot.setOccupiedSpaces(current + 1);
        parkingLogRepository.save(log);
        vehicleRepository.save(vehicle);

        Instant runAt = checkInTime.plus(15, ChronoUnit.MINUTES);
        String taskKey = parkingLot.getLotId() + "-" + vehicle.getLicensePlate();
        ScheduledFuture<?> task = taskScheduler.schedule(
                () -> {
                    autoCheckOut(vehicle.getLicensePlate());
                    scheduledAutoCheckOuts.remove(taskKey);
                },
                runAt
        );
        scheduledAutoCheckOuts.put(taskKey, task);

        return new ResponseDto("Parking Log registered successfully.");
    }

    @Override
    @Transactional
    public ResponseDto checkOutVehicle(CheckInRequestDto checkInRequestDto) {
        Vehicle vehicle = vehicleRepository.findById(checkInRequestDto.getLicensePlate())
                .orElseThrow(() -> new RuntimeException("Vehicle not found."));
        ParkingLot parkingLot = vehicle.getParkingLot();
        if (parkingLot == null) {
            throw new RuntimeException("Vehicle is not checked in.");
        }
        cancelAutoCheckOut(parkingLot.getLotId(), vehicle.getLicensePlate());

        ParkingLog log = parkingLogRepository.findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate())
                .orElseThrow(() -> new RuntimeException("Parking Log not found."));
        log.setCheckOutTime(Instant.now());
        Integer occupiedSpaces = Integer.max(parkingLot.getOccupiedSpaces() - 1, 0);
        parkingLot.setOccupiedSpaces(occupiedSpaces);
        vehicle.setParkingLot(null);
        vehicleRepository.save(vehicle);
        parkingLotRepository.save(parkingLot);

        BigDecimal cost = calculateParkingCost(parkingLot, log.getCheckInTime(), log.getCheckOutTime());
        return new ResponseDto("Parking Log registered successfully. Total cost: " + cost);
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
                () -> new RuntimeException("Parking Lot not found.")
        );
        return mapper(parkingLot);
    }

    @Override
    @Transactional
    public PageDto<VehicleDto> getParkedVehicles(String parkingLotId, Pageable pageable) {
        ParkingLot parkingLot = parkingLotRepository.findById(parkingLotId).orElseThrow(
                () -> new RuntimeException("Parking Lot not found.")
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
                .page(vehiclesPage.getPageable().getPageNumber())
                .size(vehiclesPage.getPageable().getPageSize())
                .totalElements(vehiclesPage.getTotalElements())
                .totalPages(vehiclesPage.getTotalPages())
                .build();
}

    @Override
    public void autoCheckOut(ParkingLot parkingLot, Vehicle vehicle) {
        Integer occupiedSpaces = Integer.max(parkingLot.getOccupiedSpaces() - 1, 0);
        parkingLot.setOccupiedSpaces(occupiedSpaces);
        vehicle.setParkingLot(null);
        parkingLotRepository.save(parkingLot);
        vehicleRepository.save(vehicle);
        cancelAutoCheckOut(parkingLot.getLotId(), vehicle.getLicensePlate());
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

    private void cancelAutoCheckOut(String parkingLotId, String vehicleLicensePlate) {
        log.info("Cancel auto check out of vehicle: {} in parking lot: {}", vehicleLicensePlate, parkingLotId);
        String key = parkingLotId + "-" + vehicleLicensePlate;
        ScheduledFuture<?> scheduledAutoCheckOut = scheduledAutoCheckOuts.remove(key);
        if (scheduledAutoCheckOut != null) {
            scheduledAutoCheckOut.cancel(false);
        }
    }

    @Transactional
    private void autoCheckOut(String licensePlate) {
        log.info("Checking out parking lot for licensePlate: {}", licensePlate);

        Vehicle vehicle = vehicleRepository.findById(licensePlate).orElse(null);
        if (vehicle != null && vehicle.getParkingLot() != null) {
            ParkingLot parkingLot = vehicle.getParkingLot();
            Integer occupiedSpaces = Integer.max(parkingLot.getOccupiedSpaces() - 1, 0);
            parkingLot.setOccupiedSpaces(occupiedSpaces);
            vehicle.setParkingLot(null);
            vehicleRepository.save(vehicle);
            parkingLotRepository.save(parkingLot);

            ParkingLog parkingLog = parkingLogRepository
                    .findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(parkingLot.getLotId(), vehicle.getLicensePlate())
                    .orElse(null);
            if (parkingLog != null) {
                parkingLog.setCheckOutTime(Instant.now());
                parkingLogRepository.save(parkingLog);
            }
        }
    }

    private BigDecimal calculateParkingCost(ParkingLot parkingLot, Instant checkInTime, Instant checkOutTime) {
        Duration duration = Duration.between(checkInTime, checkOutTime);
        System.out.println(duration.toSeconds() + " seconds or " + duration.toMinutes() + " minutes");
        System.out.println(parkingLot.getCostPerMinute().multiply(BigDecimal.valueOf(duration.toMinutes())));
        return parkingLot.getCostPerMinute().multiply(BigDecimal.valueOf(duration.toSeconds() / 60));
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
}
