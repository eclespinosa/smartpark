package com.eclespinosa.parkinglotmanagement.dto;

import lombok.Data;

@Data
public class VehicleRequestDto {
    private String licensePlate;
    private String type;
    private String owner;
}
