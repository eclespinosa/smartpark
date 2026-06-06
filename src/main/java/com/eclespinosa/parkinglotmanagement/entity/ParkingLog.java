package com.eclespinosa.parkinglotmanagement.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "parking_logs")
public class ParkingLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lot_id", nullable = false)
    private ParkingLot parkingLot;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "license_plate", nullable = false)
    private Vehicle vehicle;

    @Column(name = "check_in_time", nullable = false)
    private Instant checkInTime;

    @Column(name = "check_out_time")
    private Instant checkOutTime;

    public ParkingLog(ParkingLot parkingLot, Vehicle vehicle, Instant checkInTime) {
        this.parkingLot = parkingLot;
        this.vehicle = vehicle;
        this.checkInTime = checkInTime;
    }

    @PrePersist
    public void prePersist() {
        if (checkInTime == null) {
            checkInTime = Instant.now();
        }
    }
}
