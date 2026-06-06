package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.VehicleRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import com.eclespinosa.parkinglotmanagement.enums.VehicleType;
import com.eclespinosa.parkinglotmanagement.exception.InvalidVehicleTypeException;
import com.eclespinosa.parkinglotmanagement.exception.VehicleAlreadyExistsException;
import com.eclespinosa.parkinglotmanagement.repository.VehicleRepository;
import com.eclespinosa.parkinglotmanagement.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Autowired
    public VehicleServiceImpl(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public ResponseDto registerVehicle(VehicleRequestDto vehicleRequestDto) {
        if (vehicleRepository.existsById(vehicleRequestDto.getLicensePlate())) {
            throw new VehicleAlreadyExistsException("Vehicle already exists.");
        }

        Vehicle vehicle = vehicleToEntity(vehicleRequestDto);
        vehicleRepository.save(vehicle);
        return new ResponseDto("Vehicle registered successfully.");
    }

    private static VehicleType getVehicleType(String type) {
        try {
            String vehicleType = type.toUpperCase();
            return VehicleType.valueOf(vehicleType);
        }  catch (IllegalArgumentException e) {
            throw new InvalidVehicleTypeException("Invalid Vehicle Type. Valid Vehicle Types are: " + Arrays.toString(VehicleType.values()));
        }
    }

    public static Vehicle vehicleToEntity(VehicleRequestDto vehicleRequestDto) {
        Vehicle vehicle = new Vehicle();
        vehicle.setLicensePlate(vehicleRequestDto.getLicensePlate());
        vehicle.setType(getVehicleType(vehicleRequestDto.getType()));
        vehicle.setOwner(vehicleRequestDto.getOwner());
        return vehicle;
    }

}
