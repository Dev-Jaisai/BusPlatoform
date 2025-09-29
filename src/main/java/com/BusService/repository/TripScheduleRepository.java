package com.BusService.repository;

import com.BusService.entity.TripSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripScheduleRepository extends JpaRepository<TripSchedule, String> {
    List<TripSchedule> findByBusBusId(String busId);
    List<TripSchedule> findByOriginCityAndDestinationCity(String originCity, String destinationCity);
    List<TripSchedule> findByTripStatus(String tripStatus);
    List<TripSchedule> findByDepartureDateTimeBetween(LocalDateTime start, LocalDateTime end);
    List<TripSchedule> findByOriginCityAndDestinationCityAndDepartureDateTimeBetween(
            String originCity, String destinationCity, LocalDateTime start, LocalDateTime end);

    @Query("SELECT t FROM TripSchedule t WHERE t.originCity = :originCity AND t.destinationCity = :destinationCity " +
            "AND DATE(t.departureDateTime) = DATE(:departureDate) AND t.availableSeats > 0 AND t.tripStatus = 'SCHEDULED'")
    List<TripSchedule> findAvailableTrips(@Param("originCity") String originCity,
                                          @Param("destinationCity") String destinationCity,
                                          @Param("departureDate") LocalDateTime departureDate);

    List<TripSchedule> findByAvailableSeatsGreaterThan(Integer seats);
    Optional<TripSchedule> findByBusBusIdAndDepartureDateTime(String busId, LocalDateTime departureDateTime);
}