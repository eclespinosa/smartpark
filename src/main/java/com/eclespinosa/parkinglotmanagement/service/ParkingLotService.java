package com.eclespinosa.parkinglotmanagement.service;

import com.eclespinosa.parkinglotmanagement.dto.*;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import org.springframework.data.domain.Pageable;

public interface ParkingLotService {
    ResponseDto registerParkingLot(ParkingLotRequestDto parkingLot);

    ResponseDto checkInVehicle(CheckInOutRequestDto checkInOutRequestDto);

    CheckoutResponseDto checkOutVehicle(CheckInOutRequestDto checkInOutRequestDto);

    PageDto<ParkingLotStatusDto> getParkingLotStatus(Pageable pageable);

    ParkingLotStatusDto getParkingLotStatus(String parkingLotId);

    PageDto<VehicleDto> getParkedVehicles(String parkingLotId, Pageable pageable);

    void autoCheckOut(ParkingLog parkingLog);
}
