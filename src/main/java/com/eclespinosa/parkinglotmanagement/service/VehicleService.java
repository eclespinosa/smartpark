package com.eclespinosa.parkinglotmanagement.service;

import com.eclespinosa.parkinglotmanagement.dto.VehicleRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;

public interface VehicleService {
    ResponseDto registerVehicle(VehicleRequestDto vehicleRequestDto);
}
