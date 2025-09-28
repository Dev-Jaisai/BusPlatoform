package com.BusService.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusDTO {
    private String busId;
    private String busNumber;
    private String operatorId;
    private String operatorName;
    private String busType;
    private Integer totalSeats;
    private String amenities;
    private String registrationNumber;
    private String insuranceNumber;
    private LocalDate insuranceValidUntil;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}