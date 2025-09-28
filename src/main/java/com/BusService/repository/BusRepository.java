package com.BusService.repository;

import com.BusService.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepository extends JpaRepository<Bus, String> {
    Optional<Bus> findByBusNumber(String busNumber);
    List<Bus> findByOperatorOperatorId(String operatorId);
    List<Bus> findByIsActiveTrue();
    List<Bus> findByBusType(String busType);
    boolean existsByBusNumber(String busNumber);
}