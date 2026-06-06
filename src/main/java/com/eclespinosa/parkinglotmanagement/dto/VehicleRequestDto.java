package com.eclespinosa.parkinglotmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class VehicleRequestDto {
    @NotBlank
    @Pattern(regexp="^[a-zA-Z0-9-]+$", message="must only contain letters, numbers, and dashes")
    private String licensePlate;

    @NotBlank
    @Pattern(regexp = "(?i)^(CAR|MOTORCYCLE|TRUCK)$", message = "must be CAR, MOTORCYCLE, OR TRUCK")
    private String type;

    @NotBlank
    @Pattern(regexp="^[a-zA-Z ]+$", message="must only contain letters and spaces")
    private String owner;
}
