package com.BusService.repository;

import com.BusService.entity.BusOperator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusOperatorRepository extends JpaRepository<BusOperator, String> {
    Optional<BusOperator> findByOperatorName(String operatorName);
    Optional<BusOperator> findByLicenseNumber(String licenseNumber);
    List<BusOperator> findByIsApprovedTrue();
    List<BusOperator> findByIsActiveTrue();
    List<BusOperator> findByIsApprovedFalse();
    boolean existsByOperatorName(String operatorName);
    boolean existsByLicenseNumber(String licenseNumber);
}