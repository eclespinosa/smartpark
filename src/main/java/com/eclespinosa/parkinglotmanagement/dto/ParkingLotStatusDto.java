package com.eclespinosa.parkinglotmanagement.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ParkingLotStatusDto {
    private String lotId;
    private String location;
    private Integer capacity;
    private Integer currentOccupancy;
    private Boolean available;
}
