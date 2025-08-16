package com.example.flight.booking.repository;

import com.example.flight.booking.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE s.source = :source AND s.destination = :destination " +
           "AND s.departureTime >= :departureTime AND s.availableSeats >= :seats")
    List<Schedule> findFlightsByRoute(@Param("source") String source,
                                     @Param("destination") String destination,
                                     @Param("departureTime") LocalDateTime departureTime,
                                     @Param("seats") Integer seats);

    @Query("SELECT s FROM Schedule s JOIN s.hops h WHERE h.source = :source AND h.destination = :destination " +
           "AND s.departureTime >= :departureTime AND s.availableSeats >= :seats")
    List<Schedule> findFlightsByRouteWithHops(@Param("source") String source,
                                             @Param("destination") String destination,
                                             @Param("departureTime") LocalDateTime departureTime,
                                             @Param("seats") Integer seats);

    @Query("SELECT s FROM Schedule s JOIN s.flight f WHERE f.flightNumber = :flightNumber " +
           "AND s.source = :source AND s.destination = :destination " +
           "AND s.departureTime = :departureTime")
    Optional<Schedule> findByFlightNumberAndRouteAndTime(@Param("flightNumber") String flightNumber,
                                                        @Param("source") String source,
                                                        @Param("destination") String destination,
                                                        @Param("departureTime") LocalDateTime departureTime);
}
