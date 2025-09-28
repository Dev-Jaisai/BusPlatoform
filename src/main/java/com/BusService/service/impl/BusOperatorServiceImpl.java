package com.BusService.service.impl;

import com.BusService.dto.BusOperatorDTO;
import com.BusService.entity.BusOperator;
import com.BusService.repository.BusOperatorRepository;
import com.BusService.service.BusOperatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BusOperatorServiceImpl implements BusOperatorService {

    @Autowired
    private BusOperatorRepository busOperatorRepository;

    @Override
    public BusOperatorDTO createOperator(BusOperatorDTO operatorDTO) {
        log.info("Creating new bus operator: {}", operatorDTO.getOperatorName());

        if (busOperatorRepository.existsByOperatorName(operatorDTO.getOperatorName())) {
            log.error("Operator already exists with name: {}", operatorDTO.getOperatorName());
            throw new RuntimeException("Operator already exists with name: " + operatorDTO.getOperatorName());//Already exists Operator
        }

        if (busOperatorRepository.existsByLicenseNumber(operatorDTO.getLicenseNumber())) {
            log.error("License number already exists: {}", operatorDTO.getLicenseNumber());
            throw new RuntimeException("License number already exists: " + operatorDTO.getLicenseNumber());
        }

        BusOperator operator = convertToEntity(operatorDTO);
        BusOperator savedOperator = busOperatorRepository.save(operator);

        log.info("Bus operator created successfully with ID: {}", savedOperator.getOperatorId());
        return convertToDTO(savedOperator);
    }

    @Override
    public BusOperatorDTO getOperatorById(String operatorId) {
        log.debug("Fetching operator by ID: {}", operatorId);

        BusOperator operator = busOperatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("Operator not found with ID: {}", operatorId);
                    return new RuntimeException("Operator not found with ID: " + operatorId);
                });

        return convertToDTO(operator);
    }

    @Override
    public BusOperatorDTO getOperatorByName(String operatorName) {
        log.debug("Fetching operator by name: {}", operatorName);

        BusOperator operator = busOperatorRepository.findByOperatorName(operatorName)
                .orElseThrow(() -> {
                    log.error("Operator not found with name: {}", operatorName);
                    return new RuntimeException("Operator not found with name: " + operatorName);
                });

        return convertToDTO(operator);
    }

    @Override
    public List<BusOperatorDTO> getAllOperators() {
        log.debug("Fetching all bus operators");

        List<BusOperator> operators = busOperatorRepository.findAll();
        log.info("Found {} operators", operators.size());

        return operators.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusOperatorDTO> getApprovedOperators() {
        log.debug("Fetching all approved operators");

        List<BusOperator> operators = busOperatorRepository.findByIsApprovedTrue();
        log.info("Found {} approved operators", operators.size());

        return operators.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusOperatorDTO> getActiveOperators() {
        log.debug("Fetching all active operators");

        List<BusOperator> operators = busOperatorRepository.findByIsActiveTrue();
        log.info("Found {} active operators", operators.size());

        return operators.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<BusOperatorDTO> getPendingApprovalOperators() {
        log.debug("Fetching operators pending approval");

        List<BusOperator> operators = busOperatorRepository.findByIsApprovedFalse();
        log.info("Found {} operators pending approval", operators.size());

        return operators.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public BusOperatorDTO updateOperator(String operatorId, BusOperatorDTO operatorDTO) {
        log.info("Updating operator with ID: {}", operatorId);

        BusOperator existingOperator = busOperatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("Operator not found for update with ID: {}", operatorId);
                    return new RuntimeException("Operator not found with ID: " + operatorId);
                });

        // Check if operator name is being changed and if it already exists
        if (!existingOperator.getOperatorName().equals(operatorDTO.getOperatorName()) &&
                busOperatorRepository.existsByOperatorName(operatorDTO.getOperatorName())) {
            log.error("Operator name already exists: {}", operatorDTO.getOperatorName());
            throw new RuntimeException("Operator name already exists: " + operatorDTO.getOperatorName());
        }

        // Check if license number is being changed and if it already exists
        if (!existingOperator.getLicenseNumber().equals(operatorDTO.getLicenseNumber()) &&
                busOperatorRepository.existsByLicenseNumber(operatorDTO.getLicenseNumber())) {
            log.error("License number already exists: {}", operatorDTO.getLicenseNumber());
            throw new RuntimeException("License number already exists: " + operatorDTO.getLicenseNumber());
        }

        // Update fields
        existingOperator.setOperatorName(operatorDTO.getOperatorName());
        existingOperator.setContactPerson(operatorDTO.getContactPerson());
        existingOperator.setEmail(operatorDTO.getEmail());
        existingOperator.setPhone(operatorDTO.getPhone());
        existingOperator.setAddress(operatorDTO.getAddress());
        existingOperator.setLicenseNumber(operatorDTO.getLicenseNumber());
        existingOperator.setIsActive(operatorDTO.getIsActive());

        BusOperator updatedOperator = busOperatorRepository.save(existingOperator);
        log.info("Operator updated successfully with ID: {}", updatedOperator.getOperatorId());

        return convertToDTO(updatedOperator);
    }

    @Override
    public void deleteOperator(String operatorId) {
        log.info("Deleting operator with ID: {}", operatorId);

        if (!busOperatorRepository.existsById(operatorId)) {
            log.error("Operator not found for deletion with ID: {}", operatorId);
            throw new RuntimeException("Operator not found with ID: " + operatorId);
        }

        busOperatorRepository.deleteById(operatorId);
        log.info("Operator deleted successfully with ID: {}", operatorId);
    }

    @Override
    public BusOperatorDTO approveOperator(String operatorId) {
        log.info("Approving operator with ID: {}", operatorId);

        BusOperator operator = busOperatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("Operator not found for approval with ID: {}", operatorId);
                    return new RuntimeException("Operator not found with ID: " + operatorId);
                });

        operator.setIsApproved(true);
        BusOperator approvedOperator = busOperatorRepository.save(operator);
        log.info("Operator approved successfully with ID: {}", operatorId);

        return convertToDTO(approvedOperator);
    }

    @Override
    public BusOperatorDTO rejectOperator(String operatorId) {
        log.info("Rejecting operator with ID: {}", operatorId);

        BusOperator operator = busOperatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("Operator not found for rejection with ID: {}", operatorId);
                    return new RuntimeException("Operator not found with ID: " + operatorId);
                });

        operator.setIsApproved(false);
        BusOperator rejectedOperator = busOperatorRepository.save(operator);
        log.info("Operator rejected successfully with ID: {}", operatorId);

        return convertToDTO(rejectedOperator);
    }

    @Override
    public BusOperatorDTO deactivateOperator(String operatorId) {
        log.info("Deactivating operator with ID: {}", operatorId);

        BusOperator operator = busOperatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("Operator not found for deactivation with ID: {}", operatorId);
                    return new RuntimeException("Operator not found with ID: " + operatorId);
                });

        operator.setIsActive(false);
        BusOperator deactivatedOperator = busOperatorRepository.save(operator);
        log.info("Operator deactivated successfully with ID: {}", operatorId);

        return convertToDTO(deactivatedOperator);
    }

    @Override
    public BusOperatorDTO activateOperator(String operatorId) {
        log.info("Activating operator with ID: {}", operatorId);

        BusOperator operator = busOperatorRepository.findById(operatorId)
                .orElseThrow(() -> {
                    log.error("Operator not found for activation with ID: {}", operatorId);
                    return new RuntimeException("Operator not found with ID: " + operatorId);
                });

        operator.setIsActive(true);
        BusOperator activatedOperator = busOperatorRepository.save(operator);
        log.info("Operator activated successfully with ID: {}", operatorId);

        return convertToDTO(activatedOperator);
    }

    private BusOperator convertToEntity(BusOperatorDTO operatorDTO) {
        return BusOperator.builder()
                .operatorId(operatorDTO.getOperatorId())
                .operatorName(operatorDTO.getOperatorName())
                .contactPerson(operatorDTO.getContactPerson())
                .email(operatorDTO.getEmail())
                .phone(operatorDTO.getPhone())
                .address(operatorDTO.getAddress())
                .licenseNumber(operatorDTO.getLicenseNumber())
                .isApproved(operatorDTO.getIsApproved())
                .isActive(operatorDTO.getIsActive())
                .createdAt(operatorDTO.getCreatedAt())
                .updatedAt(operatorDTO.getUpdatedAt())
                .build();
    }

    private BusOperatorDTO convertToDTO(BusOperator operator) {
        return BusOperatorDTO.builder()
                .operatorId(operator.getOperatorId())
                .operatorName(operator.getOperatorName())
                .contactPerson(operator.getContactPerson())
                .email(operator.getEmail())
                .phone(operator.getPhone())
                .address(operator.getAddress())
                .licenseNumber(operator.getLicenseNumber())
                .isApproved(operator.getIsApproved())
                .isActive(operator.getIsActive())
                .createdAt(operator.getCreatedAt())
                .updatedAt(operator.getUpdatedAt())
                .build();
    }
}