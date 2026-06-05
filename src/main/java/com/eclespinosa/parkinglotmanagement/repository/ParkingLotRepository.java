package com.eclespinosa.parkinglotmanagement.repository;

import com.eclespinosa.parkinglotmanagement.entity.ParkingLot;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ParkingLotRepository extends CrudRepository<ParkingLot, String> {
}
