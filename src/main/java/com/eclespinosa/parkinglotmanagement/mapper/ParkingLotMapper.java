package com.eclespinosa.parkinglotmanagement.mapper;

import com.eclespinosa.parkinglotmanagement.dto.ParkingLotRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ParkingLotStatusDto;
import com.eclespinosa.parkinglotmanagement.entity.ParkingLot;

public class ParkingLotMapper {
    public static ParkingLot ParkingLotDtoToParkingLot(ParkingLotRequestDto dto) {
        ParkingLot parkingLot = new ParkingLot();
        parkingLot.setLotId(dto.getLotId());
        parkingLot.setLocation(dto.getLocation());
        parkingLot.setCapacity(dto.getCapacity());
        parkingLot.setOccupiedSpaces(dto.getOccupiedSpaces());
        parkingLot.setCostPerMinute(dto.getCostPerMinute());
        return parkingLot;
    }

    public static ParkingLotStatusDto parkingLotStatusDto(ParkingLot parkingLot) {
        return ParkingLotStatusDto.builder()
                .lotId(parkingLot.getLotId())
                .location(parkingLot.getLocation())
                .capacity(parkingLot.getCapacity())
                .currentOccupancy(parkingLot.getOccupiedSpaces())
                .available(parkingLot.getOccupiedSpaces() < parkingLot.getCapacity())
                .build();
    }
}
