package com.BusService.service.impl;

import com.BusService.dto.BusRouteAssignmentDTO;
import com.BusService.entity.Bus;
import com.BusService.entity.BusRouteAssignment;
import com.BusService.repository.BusRepository;
import com.BusService.repository.BusRouteAssignmentRepository;
import com.BusService.service.BusRouteAssignmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BusRouteAssignmentServiceImpl implements BusRouteAssignmentService {

    @Autowired
    private BusRouteAssignmentRepository assignmentRepository;

    @Autowired
    private BusRepository busRepository;

    @Override
    public BusRouteAssignmentDTO createAssignment(BusRouteAssignmentDTO assignmentDTO) {
        log.info("Creating route assignment for bus: {} from {} to {}",
                assignmentDTO.getBusId(), assignmentDTO.getOriginCity(), assignmentDTO.getDestinationCity());

        // Check if bus exists
        Bus bus = busRepository.findById(assignmentDTO.getBusId())
                .orElseThrow(() -> {
                    log.error("Bus not found with ID: {}", assignmentDTO.getBusId());
                    return new RuntimeException("Bus not found with ID: " + assignmentDTO.getBusId());
                });

        // Check if assignment already exists
        if (assignmentRepository.existsByBusBusIdAndOriginCityAndDestinationCity(
                assignmentDTO.getBusId(), assignmentDTO.getOriginCity(), assignmentDTO.getDestinationCity())) {
            log.error("Route assignment already exists for bus {} from {} to {}",
                    assignmentDTO.getBusId(), assignmentDTO.getOriginCity(), assignmentDTO.getDestinationCity());
            throw new RuntimeException("Route assignment already exists for this bus and route");
        }

        BusRouteAssignment assignment = convertToEntity(assignmentDTO, bus);
        BusRouteAssignment savedAssignment = assignmentRepository.save(assignment);

        log.info("Route assignment created successfully with ID: {}", savedAssignment.getAssignmentId());
        return convertToDTO(savedAssignment);
    }

    @Override
    public BusRouteAssignmentDTO getAssignmentById(String assignmentId) {
        log.debug("Fetching route assignment by ID: {}", assignmentId);

        BusRouteAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> {
                    log.error("Route assignment not found with ID: {}", assignmentId);
                    return new RuntimeException("Route assignment not found with ID: " + assignmentId);
                });

        return convertToDTO(assignment);
    }

    @Override
    public List<BusRouteAssignmentDTO> getAssignmentsByBus(String busId) {
        log.debug("Fetching route assignments for bus ID: {}", busId);

        // Check if bus exists
        if (!busRepository.existsById(busId)) {
            log.error("Bus not found with ID: {}", busId);
            throw new RuntimeException("Bus not found with ID: " + busId);
        }

        List<BusRouteAssignment> assignments = assignmentRepository.findByBusBusId(busId);
        log.info("Found {} route assignments for bus ID: {}", assignments.size(), busId);

        return assignments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusRouteAssignmentDTO> getAssignmentsByRoute(String originCity, String destinationCity) {
        log.debug("Fetching route assignments from {} to {}", originCity, destinationCity);

        List<BusRouteAssignment> assignments = assignmentRepository.findByOriginCityAndDestinationCity(originCity, destinationCity);
        log.info("Found {} route assignments from {} to {}", assignments.size(), originCity, destinationCity);

        return assignments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusRouteAssignmentDTO> getActiveAssignments() {
        log.debug("Fetching all active route assignments");

        List<BusRouteAssignment> assignments = assignmentRepository.findByIsActiveTrue();
        log.info("Found {} active route assignments", assignments.size());

        return assignments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusRouteAssignmentDTO> getAllAssignments() {
        log.debug("Fetching all route assignments");

        List<BusRouteAssignment> assignments = assignmentRepository.findAll();
        log.info("Found {} route assignments", assignments.size());

        return assignments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BusRouteAssignmentDTO updateAssignment(String assignmentId, BusRouteAssignmentDTO assignmentDTO) {
        log.info("Updating route assignment with ID: {}", assignmentId);

        BusRouteAssignment existingAssignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> {
                    log.error("Route assignment not found for update with ID: {}", assignmentId);
                    return new RuntimeException("Route assignment not found with ID: " + assignmentId);
                });

        // Update fields
        if (assignmentDTO.getIsActive() != null) {
            existingAssignment.setIsActive(assignmentDTO.getIsActive());
        }
        if (assignmentDTO.getValidUntil() != null) {
            existingAssignment.setValidUntil(assignmentDTO.getValidUntil());
        }

        BusRouteAssignment updatedAssignment = assignmentRepository.save(existingAssignment);
        log.info("Route assignment updated successfully with ID: {}", assignmentId);

        return convertToDTO(updatedAssignment);
    }

    @Override
    public void deleteAssignment(String assignmentId) {
        log.info("Deleting route assignment with ID: {}", assignmentId);

        if (!assignmentRepository.existsById(assignmentId)) {
            log.error("Route assignment not found for deletion with ID: {}", assignmentId);
            throw new RuntimeException("Route assignment not found with ID: " + assignmentId);
        }

        assignmentRepository.deleteById(assignmentId);
        log.info("Route assignment deleted successfully with ID: {}", assignmentId);
    }

    @Override
    public BusRouteAssignmentDTO deactivateAssignment(String assignmentId) {
        log.info("Deactivating route assignment with ID: {}", assignmentId);

        BusRouteAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> {
                    log.error("Route assignment not found for deactivation with ID: {}", assignmentId);
                    return new RuntimeException("Route assignment not found with ID: " + assignmentId);
                });

        assignment.setIsActive(false);
        BusRouteAssignment deactivatedAssignment = assignmentRepository.save(assignment);
        log.info("Route assignment deactivated successfully with ID: {}", assignmentId);

        return convertToDTO(deactivatedAssignment);
    }

    @Override
    public BusRouteAssignmentDTO activateAssignment(String assignmentId) {
        log.info("Activating route assignment with ID: {}", assignmentId);

        BusRouteAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> {
                    log.error("Route assignment not found for activation with ID: {}", assignmentId);
                    return new RuntimeException("Route assignment not found with ID: " + assignmentId);
                });

        assignment.setIsActive(true);
        BusRouteAssignment activatedAssignment = assignmentRepository.save(assignment);
        log.info("Route assignment activated successfully with ID: {}", assignmentId);

        return convertToDTO(activatedAssignment);
    }

    @Override
    public boolean isBusAssignedToRoute(String busId, String originCity, String destinationCity) {
        log.debug("Checking if bus {} is assigned to route from {} to {}", busId, originCity, destinationCity);

        return assignmentRepository.findByBusBusIdAndOriginCityAndDestinationCity(busId, originCity, destinationCity)
                .map(BusRouteAssignment::getIsActive)
                .orElse(false);
    }

    private BusRouteAssignment convertToEntity(BusRouteAssignmentDTO assignmentDTO, Bus bus) {
        return BusRouteAssignment.builder()
                .assignmentId(assignmentDTO.getAssignmentId())
                .bus(bus)
                .originCity(assignmentDTO.getOriginCity().toUpperCase())
                .destinationCity(assignmentDTO.getDestinationCity().toUpperCase())
                .isActive(assignmentDTO.getIsActive())
                .assignedDate(assignmentDTO.getAssignedDate() != null ? assignmentDTO.getAssignedDate() : LocalDate.now())
                .validUntil(assignmentDTO.getValidUntil())
                .createdAt(assignmentDTO.getCreatedAt())
                .updatedAt(assignmentDTO.getUpdatedAt())
                .build();
    }

    private BusRouteAssignmentDTO convertToDTO(BusRouteAssignment assignment) {
        return BusRouteAssignmentDTO.builder()
                .assignmentId(assignment.getAssignmentId())
                .busId(assignment.getBus().getBusId())
                .busNumber(assignment.getBus().getBusNumber())
                .operatorName(assignment.getBus().getOperator().getOperatorName())
                .originCity(assignment.getOriginCity())
                .destinationCity(assignment.getDestinationCity())
                .isActive(assignment.getIsActive())
                .assignedDate(assignment.getAssignedDate())
                .validUntil(assignment.getValidUntil())
                .createdAt(assignment.getCreatedAt())
                .updatedAt(assignment.getUpdatedAt())
                .build();
    }
}