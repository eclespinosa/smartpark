package com.eclespinosa.parkinglotmanagement.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
@JsonPropertyOrder(value = {"lotId", "location", "capacity", "currentOccupancy", "available"})
public class ParkingLotStatusDto {
    private String lotId;
    private String location;
    private Integer capacity;
    private Integer currentOccupancy;
    private Boolean available;
}
