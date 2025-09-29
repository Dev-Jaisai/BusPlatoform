package com.BusService.controller;

import com.BusService.dto.TripScheduleDTO;
import com.BusService.service.TripScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@Slf4j
public class TripScheduleController {

    @Autowired
    private TripScheduleService tripScheduleService;

    @PostMapping
    public ResponseEntity<TripScheduleDTO> createTrip(@RequestBody TripScheduleDTO tripDTO) {
        log.info("POST /api/trips - Creating new trip");
        TripScheduleDTO createdTrip = tripScheduleService.createTrip(tripDTO);
        return ResponseEntity.ok(createdTrip);
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripScheduleDTO> getTripById(@PathVariable String tripId) {
        log.info("GET /api/trips/{} - Fetching trip by ID", tripId);
        TripScheduleDTO trip = tripScheduleService.getTripById(tripId);
        return ResponseEntity.ok(trip);
    }

    @GetMapping("/bus/{busId}")
    public ResponseEntity<List<TripScheduleDTO>> getTripsByBus(@PathVariable String busId) {
        log.info("GET /api/trips/bus/{} - Fetching trips by bus", busId);
        List<TripScheduleDTO> trips = tripScheduleService.getTripsByBus(busId);
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/route")
    public ResponseEntity<List<TripScheduleDTO>> getTripsByRoute(
            @RequestParam String origin,
            @RequestParam String destination) {
        log.info("GET /api/trips/route?origin={}&destination={} - Fetching trips by route", origin, destination);
        List<TripScheduleDTO> trips = tripScheduleService.getTripsByRoute(origin, destination);
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/available")
    public ResponseEntity<List<TripScheduleDTO>> getAvailableTrips(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureDate) {
        log.info("GET /api/trips/available?origin={}&destination={}&departureDate={} - Fetching available trips",
                origin, destination, departureDate);
        List<TripScheduleDTO> trips = tripScheduleService.getAvailableTrips(origin, destination, departureDate);
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/status/{tripStatus}")
    public ResponseEntity<List<TripScheduleDTO>> getTripsByStatus(@PathVariable String tripStatus) {
        log.info("GET /api/trips/status/{} - Fetching trips by status", tripStatus);
        List<TripScheduleDTO> trips = tripScheduleService.getTripsByStatus(tripStatus);
        return ResponseEntity.ok(trips);
    }

    @GetMapping
    public ResponseEntity<List<TripScheduleDTO>> getAllTrips() {
        log.info("GET /api/trips - Fetching all trips");
        List<TripScheduleDTO> trips = tripScheduleService.getAllTrips();
        return ResponseEntity.ok(trips);
    }

    @PutMapping("/{tripId}")
    public ResponseEntity<TripScheduleDTO> updateTrip(@PathVariable String tripId, @RequestBody TripScheduleDTO tripDTO) {
        log.info("PUT /api/trips/{} - Updating trip", tripId);
        TripScheduleDTO updatedTrip = tripScheduleService.updateTrip(tripId, tripDTO);
        return ResponseEntity.ok(updatedTrip);
    }

    @DeleteMapping("/{tripId}")
    public ResponseEntity<Void> deleteTrip(@PathVariable String tripId) {
        log.info("DELETE /api/trips/{} - Deleting trip", tripId);
        tripScheduleService.deleteTrip(tripId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{tripId}/status/{tripStatus}")
    public ResponseEntity<TripScheduleDTO> updateTripStatus(@PathVariable String tripId, @PathVariable String tripStatus) {
        log.info("PATCH /api/trips/{}/status/{} - Updating trip status", tripId, tripStatus);
        TripScheduleDTO updatedTrip = tripScheduleService.updateTripStatus(tripId, tripStatus);
        return ResponseEntity.ok(updatedTrip);
    }

    @PatchMapping("/{tripId}/seats")
    public ResponseEntity<TripScheduleDTO> updateAvailableSeats(@PathVariable String tripId, @RequestParam Integer seatsBooked) {
        log.info("PATCH /api/trips/{}/seats?seatsBooked={} - Updating available seats", tripId, seatsBooked);
        TripScheduleDTO updatedTrip = tripScheduleService.updateAvailableSeats(tripId, seatsBooked);
        return ResponseEntity.ok(updatedTrip);
    }

    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> checkBusAvailability(
            @RequestParam String busId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureDateTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime arrivalDateTime) {
        log.info("GET /api/trips/check-availability?busId={}&departureDateTime={}&arrivalDateTime={} - Checking bus availability",
                busId, departureDateTime, arrivalDateTime);
        boolean isAvailable = tripScheduleService.isBusAvailableForTrip(busId, departureDateTime, arrivalDateTime);
        return ResponseEntity.ok(isAvailable);
    }
}