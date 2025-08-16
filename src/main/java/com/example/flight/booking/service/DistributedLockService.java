package com.example.flight.booking.service;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Service for managing distributed locks using Redis to prevent overbooking scenarios.
 *
 * This service implements Redis-based distributed locking mechanism to ensure
 * seat availability consistency across multiple application instances. It uses
 * Redisson client with atomic operations to handle concurrent seat bookings
 * while maintaining data integrity.
 *
 * Key Features:
 * - Atomic seat counter operations using Redis
 * - Distributed lock acquisition with timeout
 * - Automatic lock release on failure
 * - Support for seat reservation and release operations
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@Service
public class DistributedLockService {

    @Autowired
    private RedissonClient redissonClient;

    /** Maximum time to wait for lock acquisition in seconds */
    private static final long LOCK_WAIT_TIME = 10L;

    /** Maximum time to hold the lock before automatic release in seconds */
    private static final long LOCK_LEASE_TIME = 600L; // 10 minutes

    /**
     * Attempts to lock the specified number of seats for a flight schedule.
     *
     * This method implements optimistic locking strategy by:
     * 1. Acquiring a distributed lock for the schedule
     * 2. Checking current seat availability using atomic counter
     * 3. Decrementing available seats if sufficient capacity exists
     * 4. Releasing the lock automatically after lease time
     *
     * @param scheduleId The unique identifier of the flight schedule
     * @param seatsToBook The number of seats to reserve
     * @return true if seats were successfully locked, false if insufficient capacity
     *
     * @apiNote This method uses Redis atomic operations to prevent race conditions
     *          in high-concurrency booking scenarios
     *
     * @see #releaseSeat(Long, Integer)
     * @see #initializeAvailableSeats(Long, Integer)
     */
    public boolean lockSeat(Long scheduleId, Integer seatsToBook) {
        String lockKey = "seat_lock_" + scheduleId;
        String counterKey = "available_seats_" + scheduleId;

        RLock lock = redissonClient.getLock(lockKey);
        try {
            // Attempt to acquire distributed lock with timeout
            if (lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                RAtomicLong availableSeats = redissonClient.getAtomicLong(counterKey);

                // Check if sufficient seats are available
                long currentSeats = availableSeats.get();
                if (currentSeats >= seatsToBook) {
                    // Atomically decrement available seats
                    availableSeats.addAndGet(-seatsToBook);
                    return true;
                } else {
                    // Insufficient seats available
                    return false;
                }
            }
            // Lock acquisition timeout
            return false;
        } catch (InterruptedException e) {
            // Restore interrupted status
            Thread.currentThread().interrupt();
            return false;
        } finally {
            // Release lock if held by current thread
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * Releases previously locked seats back to the available inventory.
     *
     * This method is called when:
     * - Booking creation fails and seats need to be released
     * - Booking expires and seats should be returned to inventory
     * - Booking is cancelled and seats become available again
     *
     * @param scheduleId The unique identifier of the flight schedule
     * @param seatsToRelease The number of seats to return to inventory
     *
     * @apiNote This method should be called in finally blocks or error handling
     *          to ensure seats are properly released on booking failures
     *
     * @see #lockSeat(Long, Integer)
     */
    public void releaseSeat(Long scheduleId, Integer seatsToRelease) {
        String lockKey = "seat_lock_" + scheduleId;
        String counterKey = "available_seats_" + scheduleId;

        RLock lock = redissonClient.getLock(lockKey);
        try {
            // Acquire lock to safely update seat count
            if (lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS)) {
                RAtomicLong availableSeats = redissonClient.getAtomicLong(counterKey);
                // Atomically increment available seats
                availableSeats.addAndGet(seatsToRelease);
            }
        } catch (InterruptedException e) {
            // Restore interrupted status and log warning
            Thread.currentThread().interrupt();
        } finally {
            // Ensure lock is released
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * Initializes the available seat counter for a flight schedule.
     *
     * This method should be called when:
     * - A new flight schedule is created
     * - Seat inventory needs to be reset
     * - System initialization or data migration
     *
     * @param scheduleId The unique identifier of the flight schedule
     * @param totalSeats The total number of seats available for the schedule
     *
     * @apiNote This method overwrites any existing seat count for the schedule
     */
    public void initializeAvailableSeats(Long scheduleId, Integer totalSeats) {
        String counterKey = "available_seats_" + scheduleId;
        RAtomicLong availableSeats = redissonClient.getAtomicLong(counterKey);
        availableSeats.set(totalSeats);
    }
}
