package com.example.flight.booking.service;

import com.example.flight.booking.entity.Booking;
import com.example.flight.booking.repository.BookingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class BookingExpirationService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private DistributedLockService distributedLockService;

    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void expirePendingBookings() {
        LocalDateTime now = LocalDateTime.now();

        // Find all pending bookings that have expired
        List<Booking> expiredBookings = bookingRepository.findByStatusAndExpiresAtBefore(
            Booking.BookingStatus.PENDING, now);

        for (Booking booking : expiredBookings) {
            log.info("Expiring booking: {}", booking.getPnr());

            // Release seats
            releaseSeatLocks(booking);

            // Update booking status
            booking.setStatus(Booking.BookingStatus.EXPIRED);
            bookingRepository.save(booking);
        }
    }

    private void releaseSeatLocks(Booking booking) {
        if (booking.getBookingHops() != null) {
            for (var bookingHop : booking.getBookingHops()) {
                distributedLockService.releaseSeat(
                    bookingHop.getHop().getSchedule().getId(),
                    booking.getNumberOfSeats()
                );
            }
        }
    }
}
