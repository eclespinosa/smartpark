package com.eclespinosa.parkinglotmanagement.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ParkingLotRequestDto {
    @NotBlank
    @Size(min = 1, max = 50, message = "should not exceed 50 characters.")
    private String lotId;

    @NotBlank
    private String location;

    @NotNull
    @Min(1)
    private Integer capacity;

    @PositiveOrZero
    private Integer occupiedSpaces;

    @NotNull
    @PositiveOrZero
    private BigDecimal costPerMinute;
}
