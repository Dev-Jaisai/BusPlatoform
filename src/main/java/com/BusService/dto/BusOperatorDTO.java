package com.BusService.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusOperatorDTO {
    private String operatorId;
    private String operatorName;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String licenseNumber;
    private Boolean isApproved;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}