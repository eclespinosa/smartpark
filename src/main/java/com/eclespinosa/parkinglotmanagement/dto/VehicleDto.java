package com.eclespinosa.parkinglotmanagement.dto;

import com.eclespinosa.parkinglotmanagement.enums.VehicleType;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonPropertyOrder(value = {"licensePlate", "vehicleType", "owner"})
public class VehicleDto {
    private String licensePlate;
    private VehicleType vehicleType;
    private String owner;
}
