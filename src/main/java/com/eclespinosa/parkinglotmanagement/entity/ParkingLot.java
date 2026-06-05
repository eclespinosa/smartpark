package com.eclespinosa.parkinglotmanagement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "parking_lots")
public class ParkingLot {

    @Id
    @Column(name = "lot_id", unique = true, nullable = false, length = 50)
    private String lotId;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "occupied_spaces", nullable = false)
    private Integer occupiedSpaces;

    @Column(name = "cost_per_minute", nullable = false)
    private BigDecimal costPerMinute;

    @PrePersist
    public void prePersist() {
        if (capacity == null) {
            capacity = 0;
        }
        if (occupiedSpaces == null) {
            occupiedSpaces = 0;
        }
        if (costPerMinute == null) {
            costPerMinute = BigDecimal.ZERO;
        }
        if (capacity > occupiedSpaces) {
            throw new IllegalStateException("Capacity exceeded");
        }
    }
}
