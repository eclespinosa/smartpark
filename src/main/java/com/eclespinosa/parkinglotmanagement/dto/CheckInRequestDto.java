package com.eclespinosa.parkinglotmanagement.dto;

import lombok.Data;

@Data
public class CheckInRequestDto {
    private String parkingLotId;
    private String licensePlate;
}
