package com.eclespinosa.parkinglotmanagement.repository;

import com.eclespinosa.parkinglotmanagement.entity.ParkingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingLogRepository extends JpaRepository<ParkingLog, Long> {
    Optional<ParkingLog> findByParkingLot_LotIdAndVehicle_LicensePlateAndCheckOutTimeIsNull(String parkingLotId, String vehicleLotId);
    List<ParkingLog> findByCheckOutTimeIsNullAndCheckInTimeBefore(Instant cutoff);
}
