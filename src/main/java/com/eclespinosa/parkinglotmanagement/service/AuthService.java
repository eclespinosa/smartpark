package com.eclespinosa.parkinglotmanagement.service;

import com.eclespinosa.parkinglotmanagement.dto.LoginResponseDto;
import com.eclespinosa.parkinglotmanagement.dto.RegisterLoginRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;
import jakarta.validation.Valid;

public interface AuthService {
    ResponseDto register(@Valid RegisterLoginRequestDto registerRequestDto);
    LoginResponseDto login(@Valid RegisterLoginRequestDto loginRequestDto);
}
