package com.BusService.service.impl;

import com.BusService.dto.BusDTO;
import com.BusService.entity.Bus;
import com.BusService.entity.BusOperator;
import com.BusService.repository.BusRepository;
import com.BusService.repository.BusOperatorRepository;
import com.BusService.service.BusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BusServiceImpl implements BusService {

    @Autowired
    private BusRepository busRepository;

    @Autowired
    private BusOperatorRepository busOperatorRepository; // ✅ Added

    @Override
    public BusDTO createBus(BusDTO busDTO) {
        log.info("Creating new bus with number: {}", busDTO.getBusNumber());

        // ✅ Check if operator exists
        BusOperator operator = busOperatorRepository.findById(busDTO.getOperatorId())
                .orElseThrow(() -> {
                    log.error("Operator not found with ID: {}", busDTO.getOperatorId());
                    return new RuntimeException("Operator not found with ID: " + busDTO.getOperatorId());
                });

        // ✅ Check if bus number already exists
        if (busRepository.existsByBusNumber(busDTO.getBusNumber())) {
            log.error("Bus number already exists: {}", busDTO.getBusNumber());
            throw new RuntimeException("Bus number already exists: " + busDTO.getBusNumber());
        }

        // ✅ Check if operator is approved and active
        if (!operator.getIsApproved()) {
            log.error("Operator is not approved: {}", busDTO.getOperatorId());
            throw new RuntimeException("Operator is not approved: " + busDTO.getOperatorId());
        }

        if (!operator.getIsActive()) {
            log.error("Operator is not active: {}", busDTO.getOperatorId());
            throw new RuntimeException("Operator is not active: " + busDTO.getOperatorId());
        }

        Bus bus = convertToEntity(busDTO, operator); // ✅ Pass the actual operator
        Bus savedBus = busRepository.save(bus);

        log.info("Bus created successfully with ID: {}", savedBus.getBusId());
        return convertToDTO(savedBus);
    }

    @Override
    public BusDTO getBusById(String busId) {
        log.debug("Fetching bus by ID: {}", busId);

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> {
                    log.error("Bus not found with ID: {}", busId);
                    return new RuntimeException("Bus not found with ID: " + busId);
                });

        return convertToDTO(bus);
    }

    @Override
    public BusDTO getBusByNumber(String busNumber) {
        log.debug("Fetching bus by number: {}", busNumber);

        Bus bus = busRepository.findByBusNumber(busNumber)
                .orElseThrow(() -> {
                    log.error("Bus not found with number: {}", busNumber);
                    return new RuntimeException("Bus not found with number: " + busNumber);
                });

        return convertToDTO(bus);
    }

    @Override
    public List<BusDTO> getAllBuses() {
        log.debug("Fetching all buses");

        List<Bus> buses = busRepository.findAll();
        log.info("Found {} buses", buses.size());

        return buses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusDTO> getBusesByOperator(String operatorId) {
        log.debug("Fetching buses for operator ID: {}", operatorId);

        // ✅ Check if operator exists first
        if (!busOperatorRepository.existsById(operatorId)) {
            log.error("Operator not found with ID: {}", operatorId);
            throw new RuntimeException("Operator not found with ID: " + operatorId);
        }

        List<Bus> buses = busRepository.findByOperatorOperatorId(operatorId);
        log.info("Found {} buses for operator ID: {}", buses.size(), operatorId);

        return buses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusDTO> getActiveBuses() {
        log.debug("Fetching all active buses");

        List<Bus> buses = busRepository.findByIsActiveTrue();
        log.info("Found {} active buses", buses.size());

        return buses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BusDTO updateBus(String busId, BusDTO busDTO) {
        log.info("Updating bus with ID: {}", busId);

        Bus existingBus = busRepository.findById(busId)
                .orElseThrow(() -> {
                    log.error("Bus not found for update with ID: {}", busId);
                    return new RuntimeException("Bus not found with ID: " + busId);
                });

        // ✅ Check if operator exists when updating operator ID
        if (busDTO.getOperatorId() != null && !busDTO.getOperatorId().equals(existingBus.getOperator().getOperatorId())) {
            BusOperator operator = busOperatorRepository.findById(busDTO.getOperatorId())
                    .orElseThrow(() -> {
                        log.error("Operator not found with ID: {}", busDTO.getOperatorId());
                        return new RuntimeException("Operator not found with ID: " + busDTO.getOperatorId());
                    });
            existingBus.setOperator(operator);
        }

        // ✅ Check if bus number is being changed and if it already exists
        if (busDTO.getBusNumber() != null && !busDTO.getBusNumber().equals(existingBus.getBusNumber())) {
            if (busRepository.existsByBusNumber(busDTO.getBusNumber())) {
                log.error("Bus number already exists: {}", busDTO.getBusNumber());
                throw new RuntimeException("Bus number already exists: " + busDTO.getBusNumber());
            }
            existingBus.setBusNumber(busDTO.getBusNumber());
        }

        // Update other fields
        if (busDTO.getBusType() != null) {
            existingBus.setBusType(busDTO.getBusType());
        }
        if (busDTO.getTotalSeats() != null) {
            existingBus.setTotalSeats(busDTO.getTotalSeats());
        }
        if (busDTO.getAmenities() != null) {
            existingBus.setAmenities(busDTO.getAmenities());
        }
        if (busDTO.getRegistrationNumber() != null) {
            existingBus.setRegistrationNumber(busDTO.getRegistrationNumber());
        }
        if (busDTO.getInsuranceNumber() != null) {
            existingBus.setInsuranceNumber(busDTO.getInsuranceNumber());
        }
        if (busDTO.getInsuranceValidUntil() != null) {
            existingBus.setInsuranceValidUntil(busDTO.getInsuranceValidUntil());
        }
        if (busDTO.getIsActive() != null) {
            existingBus.setIsActive(busDTO.getIsActive());
        }

        Bus updatedBus = busRepository.save(existingBus);
        log.info("Bus updated successfully with ID: {}", updatedBus.getBusId());

        return convertToDTO(updatedBus);
    }

    @Override
    public void deleteBus(String busId) {
        log.info("Deleting bus with ID: {}", busId);

        if (!busRepository.existsById(busId)) {
            log.error("Bus not found for deletion with ID: {}", busId);
            throw new RuntimeException("Bus not found with ID: " + busId);
        }

        busRepository.deleteById(busId);
        log.info("Bus deleted successfully with ID: {}", busId);
    }

    @Override
    public BusDTO deactivateBus(String busId) {
        log.info("Deactivating bus with ID: {}", busId);

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> {
                    log.error("Bus not found for deactivation with ID: {}", busId);
                    return new RuntimeException("Bus not found with ID: " + busId);
                });

        bus.setIsActive(false);
        Bus deactivatedBus = busRepository.save(bus);
        log.info("Bus deactivated successfully with ID: {}", busId);

        return convertToDTO(deactivatedBus);
    }

    @Override
    public BusDTO activateBus(String busId) {
        log.info("Activating bus with ID: {}", busId);

        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> {
                    log.error("Bus not found for activation with ID: {}", busId);
                    return new RuntimeException("Bus not found with ID: " + busId);
                });

        bus.setIsActive(true);
        Bus activatedBus = busRepository.save(bus);
        log.info("Bus activated successfully with ID: {}", busId);

        return convertToDTO(activatedBus);
    }

    // ✅ Updated method to accept actual operator from database
    private Bus convertToEntity(BusDTO busDTO, BusOperator operator) {
        return Bus.builder()
                .busId(busDTO.getBusId())
                .busNumber(busDTO.getBusNumber())
                .operator(operator) // ✅ Use the actual operator from DB
                .busType(busDTO.getBusType())
                .totalSeats(busDTO.getTotalSeats())
                .amenities(busDTO.getAmenities())
                .registrationNumber(busDTO.getRegistrationNumber())
                .insuranceNumber(busDTO.getInsuranceNumber())
                .insuranceValidUntil(busDTO.getInsuranceValidUntil())
                .isActive(busDTO.getIsActive())
                .createdAt(busDTO.getCreatedAt())
                .updatedAt(busDTO.getUpdatedAt())
                .build();
    }

    private BusDTO convertToDTO(Bus bus) {
        return BusDTO.builder()
                .busId(bus.getBusId())
                .busNumber(bus.getBusNumber())
                .operatorId(bus.getOperator().getOperatorId())
                .operatorName(bus.getOperator().getOperatorName())
                .busType(bus.getBusType())
                .totalSeats(bus.getTotalSeats())
                .amenities(bus.getAmenities())
                .registrationNumber(bus.getRegistrationNumber())
                .insuranceNumber(bus.getInsuranceNumber())
                .insuranceValidUntil(bus.getInsuranceValidUntil())
                .isActive(bus.getIsActive())
                .createdAt(bus.getCreatedAt())
                .updatedAt(bus.getUpdatedAt())
                .build();
    }
}