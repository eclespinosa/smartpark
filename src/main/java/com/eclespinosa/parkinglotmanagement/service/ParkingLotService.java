package com.eclespinosa.parkinglotmanagement.service;

import com.eclespinosa.parkinglotmanagement.dto.*;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLot;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import org.springframework.data.domain.Pageable;

public interface ParkingLotService {
    ResponseDto registerParkingLot(ParkingLotRequestDto parkingLot);

    ResponseDto checkInVehicle(CheckInRequestDto checkInRequestDto);

    ResponseDto checkOutVehicle(CheckInRequestDto checkInRequestDto);

    PageDto<ParkingLotStatusDto> getParkingLotStatus(Pageable pageable);

    ParkingLotStatusDto getParkingLotStatus(String parkingLotId);

    PageDto<VehicleDto> getParkedVehicles(String parkingLotId, Pageable pageable);

    void autoCheckOut(ParkingLot parkingLot, Vehicle vehicle);
}
