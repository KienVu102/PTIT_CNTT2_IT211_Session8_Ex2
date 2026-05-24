package com.example.session8_ex2.repository;

import com.example.session8_ex2.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumber(String flightNumber);

    @Query("select timestampdiff(hour, current_timestamp, f.departureTime) from Flight f where f.id = :flightId")
    Long getHoursUntilDeparture(@Param("flightId") Long flightId);
}
