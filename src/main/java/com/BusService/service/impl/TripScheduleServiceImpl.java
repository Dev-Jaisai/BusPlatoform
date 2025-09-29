package com.BusService.service.impl;

import com.BusService.dto.TripScheduleDTO;
import com.BusService.entity.Bus;
import com.BusService.entity.BusRouteAssignment;
import com.BusService.entity.TripSchedule;
import com.BusService.repository.BusRepository;
import com.BusService.repository.BusRouteAssignmentRepository;
import com.BusService.repository.TripScheduleRepository;
import com.BusService.service.TripScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TripScheduleServiceImpl implements TripScheduleService {

    @Autowired
    private TripScheduleRepository tripScheduleRepository;

    @Autowired
    private BusRepository busRepository;

    @Autowired
    private BusRouteAssignmentRepository assignmentRepository;

    @Override
    public TripScheduleDTO createTrip(TripScheduleDTO tripDTO) {
        log.info("Creating new trip for bus: {} from {} to {}",
                tripDTO.getBusId(), tripDTO.getOriginCity(), tripDTO.getDestinationCity());

        // Check if bus exists
        Bus bus = busRepository.findById(tripDTO.getBusId())
                .orElseThrow(() -> {
                    log.error("Bus not found with ID: {}", tripDTO.getBusId());
                    return new RuntimeException("Bus not found with ID: " + tripDTO.getBusId());
                });

        // Check if bus is assigned to this route
        boolean isAssigned = assignmentRepository.existsByBusBusIdAndOriginCityAndDestinationCity(
                tripDTO.getBusId(), tripDTO.getOriginCity(), tripDTO.getDestinationCity());

        if (!isAssigned) {
            log.error("Bus {} is not assigned to route from {} to {}",
                    tripDTO.getBusId(), tripDTO.getOriginCity(), tripDTO.getDestinationCity());
            throw new RuntimeException("Bus is not assigned to this route");
        }

        // Check if bus is available for the trip timing
        if (!isBusAvailableForTrip(tripDTO.getBusId(), tripDTO.getDepartureDateTime(), tripDTO.getArrivalDateTime())) {
            log.error("Bus {} is not available for the requested trip timing", tripDTO.getBusId());
            throw new RuntimeException("Bus is not available for the requested trip timing");
        }

        // Validate departure and arrival times
        if (tripDTO.getArrivalDateTime().isBefore(tripDTO.getDepartureDateTime())) {
            log.error("Arrival time cannot be before departure time");
            throw new RuntimeException("Arrival time cannot be before departure time");
        }

        TripSchedule trip = convertToEntity(tripDTO, bus);
        TripSchedule savedTrip = tripScheduleRepository.save(trip);

        log.info("Trip created successfully with ID: {}", savedTrip.getTripId());
        return convertToDTO(savedTrip);
    }

    @Override
    public TripScheduleDTO getTripById(String tripId) {
        log.debug("Fetching trip by ID: {}", tripId);

        TripSchedule trip = tripScheduleRepository.findById(tripId)
                .orElseThrow(() -> {
                    log.error("Trip not found with ID: {}", tripId);
                    return new RuntimeException("Trip not found with ID: " + tripId);
                });

        return convertToDTO(trip);
    }

    @Override
    public List<TripScheduleDTO> getTripsByBus(String busId) {
        log.debug("Fetching trips for bus ID: {}", busId);

        // Check if bus exists
        if (!busRepository.existsById(busId)) {
            log.error("Bus not found with ID: {}", busId);
            throw new RuntimeException("Bus not found with ID: " + busId);
        }

        List<TripSchedule> trips = tripScheduleRepository.findByBusBusId(busId);
        log.info("Found {} trips for bus ID: {}", trips.size(), busId);

        return trips.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TripScheduleDTO> getTripsByRoute(String originCity, String destinationCity) {
        log.debug("Fetching trips from {} to {}", originCity, destinationCity);

        List<TripSchedule> trips = tripScheduleRepository.findByOriginCityAndDestinationCity(originCity, destinationCity);
        log.info("Found {} trips from {} to {}", trips.size(), originCity, destinationCity);

        return trips.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TripScheduleDTO> getAvailableTrips(String originCity, String destinationCity, LocalDateTime departureDate) {
        log.debug("Fetching available trips from {} to {} on {}", originCity, destinationCity, departureDate);

        List<TripSchedule> trips = tripScheduleRepository.findAvailableTrips(originCity, destinationCity, departureDate);
        log.info("Found {} available trips from {} to {} on {}", trips.size(), originCity, destinationCity, departureDate);

        return trips.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TripScheduleDTO> getTripsByStatus(String tripStatus) {
        log.debug("Fetching trips with status: {}", tripStatus);

        List<TripSchedule> trips = tripScheduleRepository.findByTripStatus(tripStatus);
        log.info("Found {} trips with status: {}", trips.size(), tripStatus);

        return trips.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TripScheduleDTO> getAllTrips() {
        log.debug("Fetching all trips");

        List<TripSchedule> trips = tripScheduleRepository.findAll();
        log.info("Found {} trips", trips.size());

        return trips.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TripScheduleDTO updateTrip(String tripId, TripScheduleDTO tripDTO) {
        log.info("Updating trip with ID: {}", tripId);

        TripSchedule existingTrip = tripScheduleRepository.findById(tripId)
                .orElseThrow(() -> {
                    log.error("Trip not found for update with ID: {}", tripId);
                    return new RuntimeException("Trip not found with ID: " + tripId);
                });

        // Update fields
        if (tripDTO.getDepartureDateTime() != null) {
            existingTrip.setDepartureDateTime(tripDTO.getDepartureDateTime());
        }
        if (tripDTO.getArrivalDateTime() != null) {
            existingTrip.setArrivalDateTime(tripDTO.getArrivalDateTime());
        }
        if (tripDTO.getBaseFareAmount() != null) {
            existingTrip.setBaseFareAmount(tripDTO.getBaseFareAmount());
        }
        if (tripDTO.getAvailableSeats() != null) {
            existingTrip.setAvailableSeats(tripDTO.getAvailableSeats());
        }
        if (tripDTO.getTripStatus() != null) {
            existingTrip.setTripStatus(tripDTO.getTripStatus());
        }

        TripSchedule updatedTrip = tripScheduleRepository.save(existingTrip);
        log.info("Trip updated successfully with ID: {}", tripId);

        return convertToDTO(updatedTrip);
    }

    @Override
    public void deleteTrip(String tripId) {
        log.info("Deleting trip with ID: {}", tripId);

        if (!tripScheduleRepository.existsById(tripId)) {
            log.error("Trip not found for deletion with ID: {}", tripId);
            throw new RuntimeException("Trip not found with ID: " + tripId);
        }

        tripScheduleRepository.deleteById(tripId);
        log.info("Trip deleted successfully with ID: {}", tripId);
    }

    @Override
    public TripScheduleDTO updateTripStatus(String tripId, String tripStatus) {
        log.info("Updating trip status to {} for trip ID: {}", tripStatus, tripId);

        TripSchedule trip = tripScheduleRepository.findById(tripId)
                .orElseThrow(() -> {
                    log.error("Trip not found for status update with ID: {}", tripId);
                    return new RuntimeException("Trip not found with ID: " + tripId);
                });

        trip.setTripStatus(tripStatus);
        TripSchedule updatedTrip = tripScheduleRepository.save(trip);
        log.info("Trip status updated successfully to {} for trip ID: {}", tripStatus, tripId);

        return convertToDTO(updatedTrip);
    }

    @Override
    public TripScheduleDTO updateAvailableSeats(String tripId, Integer seatsBooked) {
        log.info("Updating available seats for trip ID: {}, seats booked: {}", tripId, seatsBooked);

        TripSchedule trip = tripScheduleRepository.findById(tripId)
                .orElseThrow(() -> {
                    log.error("Trip not found for seat update with ID: {}", tripId);
                    return new RuntimeException("Trip not found with ID: " + tripId);
                });

        int newAvailableSeats = trip.getAvailableSeats() - seatsBooked;
        if (newAvailableSeats < 0) {
            log.error("Not enough seats available. Requested: {}, Available: {}", seatsBooked, trip.getAvailableSeats());
            throw new RuntimeException("Not enough seats available");
        }

        trip.setAvailableSeats(newAvailableSeats);
        TripSchedule updatedTrip = tripScheduleRepository.save(trip);
        log.info("Available seats updated to {} for trip ID: {}", newAvailableSeats, tripId);

        return convertToDTO(updatedTrip);
    }

    @Override
    public boolean isBusAvailableForTrip(String busId, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime) {
        log.debug("Checking bus availability for bus {} from {} to {}", busId, departureDateTime, arrivalDateTime);

        // Check if bus has any overlapping trips
        List<TripSchedule> overlappingTrips = tripScheduleRepository.findByBusBusId(busId)
                .stream()
                .filter(trip -> isTimeOverlapping(
                        trip.getDepartureDateTime(),
                        trip.getArrivalDateTime(),
                        departureDateTime,
                        arrivalDateTime
                ))
                .collect(Collectors.toList());

        boolean isAvailable = overlappingTrips.isEmpty();
        log.debug("Bus {} availability: {}", busId, isAvailable ? "Available" : "Not Available");

        return isAvailable;
    }

    private boolean isTimeOverlapping(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private TripSchedule convertToEntity(TripScheduleDTO tripDTO, Bus bus) {
        return TripSchedule.builder()
                .tripId(tripDTO.getTripId())
                .bus(bus)
                .originCity(tripDTO.getOriginCity().toUpperCase())
                .destinationCity(tripDTO.getDestinationCity().toUpperCase())
                .departureDateTime(tripDTO.getDepartureDateTime())
                .arrivalDateTime(tripDTO.getArrivalDateTime())
                .baseFareAmount(tripDTO.getBaseFareAmount())
                .availableSeats(tripDTO.getAvailableSeats() != null ? tripDTO.getAvailableSeats() : bus.getTotalSeats())
                .tripStatus(tripDTO.getTripStatus() != null ? tripDTO.getTripStatus() : "SCHEDULED")
                .createdAt(tripDTO.getCreatedAt())
                .updatedAt(tripDTO.getUpdatedAt())
                .build();
    }

    private TripScheduleDTO convertToDTO(TripSchedule trip) {
        return TripScheduleDTO.builder()
                .tripId(trip.getTripId())
                .busId(trip.getBus().getBusId())
                .busNumber(trip.getBus().getBusNumber())
                .operatorName(trip.getBus().getOperator().getOperatorName())
                .busType(trip.getBus().getBusType())
                .originCity(trip.getOriginCity())
                .destinationCity(trip.getDestinationCity())
                .departureDateTime(trip.getDepartureDateTime())
                .arrivalDateTime(trip.getArrivalDateTime())
                .baseFareAmount(trip.getBaseFareAmount())
                .availableSeats(trip.getAvailableSeats())
                .tripStatus(trip.getTripStatus())
                .createdAt(trip.getCreatedAt())
                .updatedAt(trip.getUpdatedAt())
                .build();
    }
}