package com.eclespinosa.parkinglotmanagement.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ParkingLotParkedVehiclesDto {
    private String parkingLotId;
    List<VehicleDto> parkedVehicles;
}
