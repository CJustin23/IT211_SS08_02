package com.example.b2_ss08_it211.repository;

import com.example.b2_ss08_it211.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    Optional<Flight> findByFlightNumber(String flightNumber);

    @Query("SELECT FUNCTION('TIMESTAMPDIFF', HOUR, CURRENT_TIMESTAMP, f.departureTime) FROM Flight f WHERE f.id = :flightId")
    Long getHoursUntilDeparture(@Param("flightId") Long flightId);
}
