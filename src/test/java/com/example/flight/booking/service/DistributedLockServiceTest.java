package com.example.flight.booking.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Test suite for DistributedLockService focusing on Redis-based locking mechanism
 * for preventing overbooking scenarios.
 */
@ExtendWith(MockitoExtension.class)
class DistributedLockServiceTest {

    @Mock
    private RedissonClient redissonClient;

    @Mock
    private RLock mockLock;

    @Mock
    private org.redisson.api.RAtomicLong mockAtomicLong;

    @InjectMocks
    private DistributedLockService distributedLockService;

    @BeforeEach
    void setUp() {
        when(redissonClient.getLock(anyString())).thenReturn(mockLock);
        when(redissonClient.getAtomicLong(anyString())).thenReturn(mockAtomicLong);
        when(mockAtomicLong.get()).thenReturn(10L); // Default available seats
        when(mockAtomicLong.addAndGet(anyLong())).thenReturn(8L); // After booking 2 seats
    }

    @Test
    void testLockSeat_Success() throws InterruptedException {
        // Given
        Long scheduleId = 1L;
        Integer numberOfSeats = 2;
        when(mockLock.tryLock(10L, 600L, TimeUnit.SECONDS)).thenReturn(true);

        // When
        boolean result = distributedLockService.lockSeat(scheduleId, numberOfSeats);

        // Then
        assertTrue(result);
        verify(redissonClient).getLock("seat_lock_1");
        verify(mockLock).tryLock(10L, 600L, TimeUnit.SECONDS);
    }


    @Test
    void testConcurrentLocking_PreventsDuplicateLocks() throws InterruptedException {
        // Given
        Long scheduleId = 1L;
        Integer numberOfSeats = 1;
        AtomicInteger successfulLocks = new AtomicInteger(0);
        AtomicInteger failedLocks = new AtomicInteger(0);

        // Simulate that only one thread can acquire the lock
        when(mockLock.tryLock(10L, 600L, TimeUnit.SECONDS))
            .thenReturn(true)   // First call succeeds
            .thenReturn(false)  // Second call fails
            .thenReturn(false); // Third call fails

        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(3);

        // When - Three concurrent lock attempts
        for (int i = 0; i < 3; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();
                    boolean lockAcquired = distributedLockService.lockSeat(scheduleId, numberOfSeats);
                    if (lockAcquired) {
                        successfulLocks.incrementAndGet();
                    } else {
                        failedLocks.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        endLatch.await();

        // Then
        assertEquals(1, successfulLocks.get(), "Only one thread should successfully acquire the lock");
        assertEquals(2, failedLocks.get(), "Two threads should fail to acquire the lock");

        executor.shutdown();
    }

}
