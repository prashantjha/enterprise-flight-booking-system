package com.example.flight.booking.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.flight.booking.entity.Booking;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
  Optional<Booking> findByBookingUuid(UUID bookingUuid);

  Optional<Booking> findByPnr(String pnr);

  List<Booking> findByStatusAndExpiresAtBefore(
      Booking.BookingStatus status, LocalDateTime expiresAt);
}
