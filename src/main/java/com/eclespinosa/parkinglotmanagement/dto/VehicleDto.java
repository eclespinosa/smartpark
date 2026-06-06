package com.eclespinosa.parkinglotmanagement.dto;

import com.eclespinosa.parkinglotmanagement.enums.VehicleType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VehicleDto {
    private String licensePlate;
    private VehicleType vehicleType;
    private String owner;
}
