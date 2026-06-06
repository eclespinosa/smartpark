package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.VehicleRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;
import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import com.eclespinosa.parkinglotmanagement.exception.VehicleAlreadyExistsException;
import com.eclespinosa.parkinglotmanagement.mapper.VehicleMapper;
import com.eclespinosa.parkinglotmanagement.repository.VehicleRepository;
import com.eclespinosa.parkinglotmanagement.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

        Vehicle vehicle = VehicleMapper.vehicleToEntity(vehicleRequestDto);
        vehicleRepository.save(vehicle);
        return new ResponseDto("Vehicle registered successfully.");
    }
}
