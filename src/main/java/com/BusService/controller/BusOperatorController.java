package com.BusService.controller;

import com.BusService.dto.BusOperatorDTO;
import com.BusService.service.BusOperatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operators")
@Slf4j
public class BusOperatorController {

    @Autowired
    private BusOperatorService busOperatorService;

    @PostMapping
    public ResponseEntity<BusOperatorDTO> createOperator(@RequestBody BusOperatorDTO operatorDTO) {
        log.info("POST /api/operators - Creating new bus operator");
        BusOperatorDTO createdOperator = busOperatorService.createOperator(operatorDTO);
        return ResponseEntity.ok(createdOperator);
    }

    @GetMapping("/{operatorId}")
    public ResponseEntity<BusOperatorDTO> getOperatorById(@PathVariable String operatorId) {
        log.info("GET /api/operators/{} - Fetching operator by ID", operatorId);
        BusOperatorDTO operator = busOperatorService.getOperatorById(operatorId);
        return ResponseEntity.ok(operator);
    }

    @GetMapping("/name/{operatorName}")
    public ResponseEntity<BusOperatorDTO> getOperatorByName(@PathVariable String operatorName) {
        log.info("GET /api/operators/name/{} - Fetching operator by name", operatorName);
        BusOperatorDTO operator = busOperatorService.getOperatorByName(operatorName);
        return ResponseEntity.ok(operator);
    }

    @GetMapping
    public ResponseEntity<List<BusOperatorDTO>> getAllOperators() {
        log.info("GET /api/operators - Fetching all operators");
        List<BusOperatorDTO> operators = busOperatorService.getAllOperators();
        return ResponseEntity.ok(operators);
    }

    @GetMapping("/approved")
    public ResponseEntity<List<BusOperatorDTO>> getApprovedOperators() {
        log.info("GET /api/operators/approved - Fetching approved operators");
        List<BusOperatorDTO> operators = busOperatorService.getApprovedOperators();
        return ResponseEntity.ok(operators);
    }

    @GetMapping("/active")
    public ResponseEntity<List<BusOperatorDTO>> getActiveOperators() {
        log.info("GET /api/operators/active - Fetching active operators");
        List<BusOperatorDTO> operators = busOperatorService.getActiveOperators();
        return ResponseEntity.ok(operators);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<BusOperatorDTO>> getPendingApprovalOperators() {
        log.info("GET /api/operators/pending - Fetching pending approval operators");
        List<BusOperatorDTO> operators = busOperatorService.getPendingApprovalOperators();
        return ResponseEntity.ok(operators);
    }

    @PutMapping("/{operatorId}")
    public ResponseEntity<BusOperatorDTO> updateOperator(@PathVariable String operatorId, @RequestBody BusOperatorDTO operatorDTO) {
        log.info("PUT /api/operators/{} - Updating operator", operatorId);
        BusOperatorDTO updatedOperator = busOperatorService.updateOperator(operatorId, operatorDTO);
        return ResponseEntity.ok(updatedOperator);
    }

    @DeleteMapping("/{operatorId}")
    public ResponseEntity<Void> deleteOperator(@PathVariable String operatorId) {
        log.info("DELETE /api/operators/{} - Deleting operator", operatorId);
        busOperatorService.deleteOperator(operatorId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{operatorId}/approve")
    public ResponseEntity<BusOperatorDTO> approveOperator(@PathVariable String operatorId) {
        log.info("PATCH /api/operators/{}/approve - Approving operator", operatorId);
        BusOperatorDTO approvedOperator = busOperatorService.approveOperator(operatorId);
        return ResponseEntity.ok(approvedOperator);
    }

    @PatchMapping("/{operatorId}/reject")
    public ResponseEntity<BusOperatorDTO> rejectOperator(@PathVariable String operatorId) {
        log.info("PATCH /api/operators/{}/reject - Rejecting operator", operatorId);
        BusOperatorDTO rejectedOperator = busOperatorService.rejectOperator(operatorId);
        return ResponseEntity.ok(rejectedOperator);
    }

    @PatchMapping("/{operatorId}/deactivate")
    public ResponseEntity<BusOperatorDTO> deactivateOperator(@PathVariable String operatorId) {
        log.info("PATCH /api/operators/{}/deactivate - Deactivating operator", operatorId);
        BusOperatorDTO deactivatedOperator = busOperatorService.deactivateOperator(operatorId);
        return ResponseEntity.ok(deactivatedOperator);
    }

    @PatchMapping("/{operatorId}/activate")
    public ResponseEntity<BusOperatorDTO> activateOperator(@PathVariable String operatorId) {
        log.info("PATCH /api/operators/{}/activate - Activating operator", operatorId);
        BusOperatorDTO activatedOperator = busOperatorService.activateOperator(operatorId);
        return ResponseEntity.ok(activatedOperator);
    }
}