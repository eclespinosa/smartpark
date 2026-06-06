package com.eclespinosa.parkinglotmanagement.dto;

import com.eclespinosa.parkinglotmanagement.dto.validationgroup.CheckInGroup;
import com.eclespinosa.parkinglotmanagement.dto.validationgroup.CheckOutGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CheckInOutRequestDto {
    @NotBlank(groups = {CheckInGroup.class})
    @Size(min = 1, max = 50, message = "should not exceed 50 characters.", groups = {CheckInGroup.class})
    private String parkingLotId;

    @NotBlank(groups = {CheckInGroup.class, CheckOutGroup.class})
    @Pattern(regexp="^[a-zA-Z0-9-]+$", message="must only contain letters, numbers, and dashes", groups = {CheckOutGroup.class})
    private String licensePlate;
}
