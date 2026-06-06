package com.eclespinosa.parkinglotmanagement.mapper;

import com.eclespinosa.parkinglotmanagement.dto.VehicleRequestDto;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import com.eclespinosa.parkinglotmanagement.enums.VehicleType;
import com.eclespinosa.parkinglotmanagement.exception.InvalidVehicleTypeException;

import java.util.Arrays;

public class VehicleMapper {
    public static Vehicle vehicleToEntity(VehicleRequestDto vehicleRequestDto) {
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(vehicleRequestDto.getLicensePlate());
        vehicle.setType(getVehicleType(vehicleRequestDto.getType()));
        vehicle.setOwner(vehicleRequestDto.getOwner());
        return vehicle;
    }

    private static VehicleType getVehicleType(String type) {
        try {
            String vehicleType = type.toUpperCase();
            return VehicleType.valueOf(vehicleType);
        }  catch (IllegalArgumentException e) {
            throw new InvalidVehicleTypeException("Invalid Vehicle Type. Valid Vehicle Types are: " + Arrays.toString(VehicleType.values()));
        }
    }
}
