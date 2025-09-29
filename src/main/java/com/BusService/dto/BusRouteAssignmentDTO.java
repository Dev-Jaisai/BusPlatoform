package com.BusService.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusRouteAssignmentDTO {
    private String assignmentId;
    private String busId;
    private String busNumber;
    private String operatorName;
    private String originCity;
    private String destinationCity;
    private Boolean isActive;
    private LocalDate assignedDate;
    private LocalDate validUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}