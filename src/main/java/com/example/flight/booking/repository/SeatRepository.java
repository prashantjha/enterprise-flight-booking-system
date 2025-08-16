package com.example.flight.booking.repository;

import com.example.flight.booking.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    @Query("SELECT s FROM Seat s WHERE s.flight.id = :flightId AND s.isAvailable = true")
    List<Seat> findAvailableSeats(@Param("flightId") Long flightId);

    @Query("SELECT s FROM Seat s WHERE s.flight.id = :flightId AND s.seatClass = :seatClass AND s.isAvailable = true")
    List<Seat> findAvailableSeatsByClass(@Param("flightId") Long flightId, @Param("seatClass") Seat.SeatClass seatClass);
}
