package com.eclespinosa.parkinglotmanagement.dto;

import lombok.*;

import java.time.Instant;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ErrorResponseDto {
    private Instant timestamp;
    private int  status;
    private String error;
    private String message;
    private String path;
}
