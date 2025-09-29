package com.BusService.service;

import com.BusService.dto.TripScheduleDTO;
import java.time.LocalDateTime;
import java.util.List;

public interface TripScheduleService {
    TripScheduleDTO createTrip(TripScheduleDTO tripDTO);
    TripScheduleDTO getTripById(String tripId);
    List<TripScheduleDTO> getTripsByBus(String busId);
    List<TripScheduleDTO> getTripsByRoute(String originCity, String destinationCity);
    List<TripScheduleDTO> getAvailableTrips(String originCity, String destinationCity, LocalDateTime departureDate);
    List<TripScheduleDTO> getTripsByStatus(String tripStatus);
    List<TripScheduleDTO> getAllTrips();
    TripScheduleDTO updateTrip(String tripId, TripScheduleDTO tripDTO);
    void deleteTrip(String tripId);
    TripScheduleDTO updateTripStatus(String tripId, String tripStatus);
    TripScheduleDTO updateAvailableSeats(String tripId, Integer seatsBooked);
    boolean isBusAvailableForTrip(String busId, LocalDateTime departureDateTime, LocalDateTime arrivalDateTime);
}