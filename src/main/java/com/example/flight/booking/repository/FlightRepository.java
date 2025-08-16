package com.example.flight.booking.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.flight.booking.entity.Flight;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
  Optional<Flight> findByFlightNumber(String flightNumber);
}
