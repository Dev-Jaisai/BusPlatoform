package com.BusService.controller;

import com.BusService.dto.BusDTO;
import com.BusService.service.BusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buses")
@Slf4j
public class BusController {

    @Autowired
    private BusService busService;

    @PostMapping
    public ResponseEntity<BusDTO> createBus(@RequestBody BusDTO busDTO) {
        log.info("POST /api/buses - Creating new bus");
        BusDTO createdBus = busService.createBus(busDTO);
        return ResponseEntity.ok(createdBus);
    }

    @GetMapping("/{busId}")
    public ResponseEntity<BusDTO> getBusById(@PathVariable String busId) {
        log.info("GET /api/buses/{} - Fetching bus by ID", busId);
        BusDTO bus = busService.getBusById(busId);
        return ResponseEntity.ok(bus);
    }

    @GetMapping("/number/{busNumber}")
    public ResponseEntity<BusDTO> getBusByNumber(@PathVariable String busNumber) {
        log.info("GET /api/buses/number/{} - Fetching bus by number", busNumber);
        BusDTO bus = busService.getBusByNumber(busNumber);
        return ResponseEntity.ok(bus);
    }

    @GetMapping
    public ResponseEntity<List<BusDTO>> getAllBuses() {
        log.info("GET /api/buses - Fetching all buses");
        List<BusDTO> buses = busService.getAllBuses();
        return ResponseEntity.ok(buses);
    }

    @GetMapping("/operator/{operatorId}")
    public ResponseEntity<List<BusDTO>> getBusesByOperator(@PathVariable String operatorId) {
        log.info("GET /api/buses/operator/{} - Fetching buses by operator", operatorId);
        List<BusDTO> buses = busService.getBusesByOperator(operatorId);
        return ResponseEntity.ok(buses);
    }

    @GetMapping("/active")
    public ResponseEntity<List<BusDTO>> getActiveBuses() {
        log.info("GET /api/buses/active - Fetching active buses");
        List<BusDTO> buses = busService.getActiveBuses();
        return ResponseEntity.ok(buses);
    }

    @PutMapping("/{busId}")
    public ResponseEntity<BusDTO> updateBus(@PathVariable String busId, @RequestBody BusDTO busDTO) {
        log.info("PUT /api/buses/{} - Updating bus", busId);
        BusDTO updatedBus = busService.updateBus(busId, busDTO);
        return ResponseEntity.ok(updatedBus);
    }

    @DeleteMapping("/{busId}")
    public ResponseEntity<Void> deleteBus(@PathVariable String busId) {
        log.info("DELETE /api/buses/{} - Deleting bus", busId);
        busService.deleteBus(busId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{busId}/deactivate")
    public ResponseEntity<BusDTO> deactivateBus(@PathVariable String busId) {
        log.info("PATCH /api/buses/{}/deactivate - Deactivating bus", busId);
        BusDTO deactivatedBus = busService.deactivateBus(busId);
        return ResponseEntity.ok(deactivatedBus);
    }

    @PatchMapping("/{busId}/activate")
    public ResponseEntity<BusDTO> activateBus(@PathVariable String busId) {
        log.info("PATCH /api/buses/{}/activate - Activating bus", busId);
        BusDTO activatedBus = busService.activateBus(busId);
        return ResponseEntity.ok(activatedBus);
    }
}