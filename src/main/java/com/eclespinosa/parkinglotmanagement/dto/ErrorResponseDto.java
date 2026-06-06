package com.eclespinosa.parkinglotmanagement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import java.time.Instant;
import java.util.Map;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(value = {"timestamp", "status", "error", "message", "path", "fields"})
public class ErrorResponseDto {
    private Instant timestamp;
    private int  status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> fields;
}
