package com.BusService.entity;

import lombok.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bus_operator")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class BusOperator {
    @Id
    private String operatorId;

    @Column(unique = true, nullable = false)
    private String operatorName;

    private String contactPerson;
    private String email;
    private String phone;
    private String address;

    @Column(unique = true, nullable = false)
    private String licenseNumber;

    @Builder.Default
    private Boolean isApproved = false;

    @Builder.Default
    private Boolean isActive = true;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}