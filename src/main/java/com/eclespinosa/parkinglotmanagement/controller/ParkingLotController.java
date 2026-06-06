package com.eclespinosa.parkinglotmanagement.controller;

import com.eclespinosa.parkinglotmanagement.dto.*;
import com.eclespinosa.parkinglotmanagement.dto.validationgroup.CheckInGroup;
import com.eclespinosa.parkinglotmanagement.dto.validationgroup.CheckOutGroup;
import com.eclespinosa.parkinglotmanagement.service.ParkingLotService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parking-lots")
public class ParkingLotController {

    private final ParkingLotService parkingLotService;

    @Autowired
    public ParkingLotController(ParkingLotService parkingLotService) {
        this.parkingLotService = parkingLotService;
    }

    @PostMapping("")
    public ResponseEntity<ResponseDto> registerParkingLot(@Valid @RequestBody ParkingLotRequestDto parkingLot) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(parkingLotService.registerParkingLot(parkingLot));
    }

    @PostMapping("/check-in")
    public ResponseEntity<ResponseDto> checkInVehicle(
            @Validated(CheckInGroup.class) @RequestBody CheckInOutRequestDto checkInOutRequestDto) {
        return ResponseEntity.ok()
                .body(parkingLotService.checkInVehicle(checkInOutRequestDto));
    }

    @PostMapping("/check-out")
    public ResponseEntity<CheckoutResponseDto> checkOutVehicle(
            @Validated(CheckOutGroup.class) @RequestBody CheckInOutRequestDto checkInOutRequestDto) {
        return ResponseEntity.ok().body(parkingLotService.checkOutVehicle(checkInOutRequestDto));
    }

    @GetMapping("/status")
    public ResponseEntity<PageDto<ParkingLotStatusDto>> getParkingLotStatus(@PageableDefault(sort = "lotId", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok().body(parkingLotService.getParkingLotStatus(pageable));
    }

    @GetMapping("/{lotId}/status")
    public ResponseEntity<ParkingLotStatusDto> getParkingLotStatus(@PathVariable String lotId) {
        return ResponseEntity.ok().body(parkingLotService.getParkingLotStatus(lotId));
    }

    @GetMapping("/{lotId}/vehicles")
    public ResponseEntity<PageDto<VehicleDto>> getParkingLotParkedVehicles(@PathVariable String lotId,
                                                                           @PageableDefault(sort = "licensePlate", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok().body(parkingLotService.getParkedVehicles(lotId, pageable));
    }
}
