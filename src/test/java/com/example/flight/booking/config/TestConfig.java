package com.example.flight.booking.config;

import com.example.flight.booking.service.DistributedLockService;
import com.example.flight.booking.service.SeatAllocationService;
import com.example.flight.booking.service.AddonService;
import com.example.flight.booking.service.addon.BookingComponent;
import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.entity.BookingSeat;
import com.example.flight.booking.entity.Booking;
import com.example.flight.booking.entity.Schedule;
import com.example.flight.booking.entity.Seat;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.List;
import java.util.Collections;

/**
 * Test configuration that provides mock implementations for Redis-dependent services.
 * This allows integration tests to run without requiring a Redis instance.
 */
@TestConfiguration
public class TestConfig {

    /**
     * Provides a mock DistributedLockService for testing that uses in-memory locks
     * instead of Redis distributed locks.
     */
    @Bean
    @Primary
    public DistributedLockService mockDistributedLockService() {
        return new DistributedLockService() {
            private final ConcurrentHashMap<Long, Integer> seatCounters = new ConcurrentHashMap<>();
            private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

            @Override
            public boolean lockSeat(Long scheduleId, Integer seatsToBook) {
                String lockKey = "seat-lock-" + scheduleId;
                ReentrantLock lock = locks.computeIfAbsent(lockKey, k -> new ReentrantLock());

                try {
                    if (lock.tryLock(10, java.util.concurrent.TimeUnit.SECONDS)) {
                        try {
                            // Initialize seat counter with test data if not exists
                            Integer availableSeats = seatCounters.computeIfAbsent(scheduleId, k -> 2);

                            if (availableSeats >= seatsToBook) {
                                seatCounters.put(scheduleId, availableSeats - seatsToBook);
                                return true;
                            }
                            return false;
                        } finally {
                            lock.unlock();
                        }
                    }
                    return false;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }

            @Override
            public void releaseSeat(Long scheduleId, Integer seatsToRelease) {
                String lockKey = "seat-lock-" + scheduleId;
                ReentrantLock lock = locks.computeIfAbsent(lockKey, k -> new ReentrantLock());

                try {
                    if (lock.tryLock(10, java.util.concurrent.TimeUnit.SECONDS)) {
                        try {
                            Integer availableSeats = seatCounters.getOrDefault(scheduleId, 0);
                            seatCounters.put(scheduleId, availableSeats + seatsToRelease);
                        } finally {
                            lock.unlock();
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            @Override
            public void initializeAvailableSeats(Long scheduleId, Integer totalSeats) {
                seatCounters.put(scheduleId, totalSeats);
            }
        };
    }

    /**
     * Mock seat allocation service for testing
     */
    @Bean
    @Primary
    public SeatAllocationService mockSeatAllocationService() {
        return new SeatAllocationService() {
            @Override
            public List<Seat> autoAssignSeats(Long flightId, Integer numberOfSeats) {
                // Return empty list for simplicity in testing
                // In a real scenario, this would return actual seat objects
                return Collections.emptyList();
            }

            @Override
            public List<Seat> getAvailableSeatsByClass(Long flightId, Seat.SeatClass seatClass) {
                // Return empty list for simplicity in testing
                return Collections.emptyList();
            }
        };
    }

    /**
     * Mock addon service for testing
     */
    @Bean
    @Primary
    public AddonService mockAddonService() {
        return new AddonService() {
            @Override
            public BookingComponent applyAddons(BookingComponent booking, List<BookingDTO.BookingRequest.AddonRequest> addonRequests) {
                // Return the base booking without modifications for testing
                return booking;
            }
        };
    }
}
