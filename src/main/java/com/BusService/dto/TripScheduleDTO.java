package com.BusService.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripScheduleDTO {
    private String tripId;
    private String busId;
    private String busNumber;
    private String operatorName;
    private String busType;
    private String originCity;
    private String destinationCity;
    private LocalDateTime departureDateTime;
    private LocalDateTime arrivalDateTime;
    private BigDecimal baseFareAmount;
    private Integer availableSeats;
    private String tripStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}