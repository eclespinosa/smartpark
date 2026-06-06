package com.eclespinosa.parkinglotmanagement.repository;

import com.eclespinosa.parkinglotmanagement.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.parkingLot.lotId = :lotId")
    Integer countParkedVehicles(@Param("lotId") String lotId);

    // @Query("SELECT v FROM Vehicle v WHERE v.parkingLot.lotId = :lotId")
    Page<Vehicle> findByParkingLot_LotId(String lotId, Pageable pageable);}
