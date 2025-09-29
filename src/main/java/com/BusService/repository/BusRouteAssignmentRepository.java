package com.BusService.repository;

import com.BusService.entity.BusRouteAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRouteAssignmentRepository extends JpaRepository<BusRouteAssignment, String> {
    List<BusRouteAssignment> findByBusBusId(String busId);
    List<BusRouteAssignment> findByOriginCityAndDestinationCity(String originCity, String destinationCity);
    List<BusRouteAssignment> findByIsActiveTrue();
    List<BusRouteAssignment> findByBusBusIdAndIsActiveTrue(String busId);
    boolean existsByBusBusIdAndOriginCityAndDestinationCity(String busId, String originCity, String destinationCity);
    Optional<BusRouteAssignment> findByBusBusIdAndOriginCityAndDestinationCity(String busId, String originCity, String destinationCity);
}