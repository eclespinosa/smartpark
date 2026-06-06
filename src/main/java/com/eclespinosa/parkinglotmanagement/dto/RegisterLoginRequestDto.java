package com.eclespinosa.parkinglotmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterLoginRequestDto {
    @NotBlank(message = "should not be blank")
    private String username;

    @NotBlank(message = "should not be blank")
    @Size(min = 8, message = "should be at least eight characters")
    private String password;
}
