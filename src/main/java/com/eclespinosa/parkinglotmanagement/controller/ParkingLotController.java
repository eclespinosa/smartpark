package com.eclespinosa.parkinglotmanagement.controller;

import com.eclespinosa.parkinglotmanagement.dto.*;
import com.eclespinosa.parkinglotmanagement.service.ParkingLotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<ResponseDto> registerParkingLot(@RequestBody ParkingLotRequestDto parkingLot) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(parkingLotService.registerParkingLot(parkingLot));
    }

    @PostMapping("/check-in")
    public ResponseEntity<ResponseDto> checkInVehicle(@RequestBody CheckInRequestDto checkInRequestDto) {
        return ResponseEntity.ok().body(parkingLotService.checkInVehicle(checkInRequestDto));
    }

    @PostMapping("/check-out")
    public ResponseEntity<ResponseDto> checkOutVehicle(@RequestBody CheckInRequestDto checkInRequestDto) {
        return ResponseEntity.ok().body(parkingLotService.checkOutVehicle(checkInRequestDto));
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
