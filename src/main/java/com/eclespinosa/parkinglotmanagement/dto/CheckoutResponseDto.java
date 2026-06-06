package com.eclespinosa.parkinglotmanagement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(value = {"message", "durationInMinutes", "costPerMinute", "totalCost"})
public class CheckoutResponseDto {
    private String message;
    private BigDecimal durationInMinutes;
    private BigDecimal costPerMinute;
    private BigDecimal totalCost;
}
