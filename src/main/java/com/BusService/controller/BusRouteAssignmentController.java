package com.BusService.controller;

import com.BusService.dto.BusRouteAssignmentDTO;
import com.BusService.service.BusRouteAssignmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/route-assignments")
@Slf4j
public class BusRouteAssignmentController {

    @Autowired
    private BusRouteAssignmentService assignmentService;

    @PostMapping
    public ResponseEntity<BusRouteAssignmentDTO> createAssignment(@RequestBody BusRouteAssignmentDTO assignmentDTO) {
        log.info("POST /api/route-assignments - Creating new route assignment");
        BusRouteAssignmentDTO createdAssignment = assignmentService.createAssignment(assignmentDTO);
        return ResponseEntity.ok(createdAssignment);
    }

    @GetMapping("/{assignmentId}")
    public ResponseEntity<BusRouteAssignmentDTO> getAssignmentById(@PathVariable String assignmentId) {
        log.info("GET /api/route-assignments/{} - Fetching assignment by ID", assignmentId);
        BusRouteAssignmentDTO assignment = assignmentService.getAssignmentById(assignmentId);
        return ResponseEntity.ok(assignment);
    }

    @GetMapping("/bus/{busId}")
    public ResponseEntity<List<BusRouteAssignmentDTO>> getAssignmentsByBus(@PathVariable String busId) {
        log.info("GET /api/route-assignments/bus/{} - Fetching assignments by bus", busId);
        List<BusRouteAssignmentDTO> assignments = assignmentService.getAssignmentsByBus(busId);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/route")
    public ResponseEntity<List<BusRouteAssignmentDTO>> getAssignmentsByRoute(
            @RequestParam String origin,
            @RequestParam String destination) {
        log.info("GET /api/route-assignments/route?origin={}&destination={} - Fetching assignments by route", origin, destination);
        List<BusRouteAssignmentDTO> assignments = assignmentService.getAssignmentsByRoute(origin, destination);
        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/active")
    public ResponseEntity<List<BusRouteAssignmentDTO>> getActiveAssignments() {
        log.info("GET /api/route-assignments/active - Fetching active assignments");
        List<BusRouteAssignmentDTO> assignments = assignmentService.getActiveAssignments();
        return ResponseEntity.ok(assignments);
    }

    @GetMapping
    public ResponseEntity<List<BusRouteAssignmentDTO>> getAllAssignments() {
        log.info("GET /api/route-assignments - Fetching all assignments");
        List<BusRouteAssignmentDTO> assignments = assignmentService.getAllAssignments();
        return ResponseEntity.ok(assignments);
    }

    @PutMapping("/{assignmentId}")
    public ResponseEntity<BusRouteAssignmentDTO> updateAssignment(@PathVariable String assignmentId, @RequestBody BusRouteAssignmentDTO assignmentDTO) {
        log.info("PUT /api/route-assignments/{} - Updating assignment", assignmentId);
        BusRouteAssignmentDTO updatedAssignment = assignmentService.updateAssignment(assignmentId, assignmentDTO);
        return ResponseEntity.ok(updatedAssignment);
    }

    @DeleteMapping("/{assignmentId}")
    public ResponseEntity<Void> deleteAssignment(@PathVariable String assignmentId) {
        log.info("DELETE /api/route-assignments/{} - Deleting assignment", assignmentId);
        assignmentService.deleteAssignment(assignmentId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{assignmentId}/deactivate")
    public ResponseEntity<BusRouteAssignmentDTO> deactivateAssignment(@PathVariable String assignmentId) {
        log.info("PATCH /api/route-assignments/{}/deactivate - Deactivating assignment", assignmentId);
        BusRouteAssignmentDTO deactivatedAssignment = assignmentService.deactivateAssignment(assignmentId);
        return ResponseEntity.ok(deactivatedAssignment);
    }

    @PatchMapping("/{assignmentId}/activate")
    public ResponseEntity<BusRouteAssignmentDTO> activateAssignment(@PathVariable String assignmentId) {
        log.info("PATCH /api/route-assignments/{}/activate - Activating assignment", assignmentId);
        BusRouteAssignmentDTO activatedAssignment = assignmentService.activateAssignment(assignmentId);
        return ResponseEntity.ok(activatedAssignment);
    }

    @GetMapping("/check-assignment")
    public ResponseEntity<Boolean> isBusAssignedToRoute(
            @RequestParam String busId,
            @RequestParam String origin,
            @RequestParam String destination) {
        log.info("GET /api/route-assignments/check-assignment?busId={}&origin={}&destination={} - Checking assignment", busId, origin, destination);
        boolean isAssigned = assignmentService.isBusAssignedToRoute(busId, origin, destination);
        return ResponseEntity.ok(isAssigned);
    }
}