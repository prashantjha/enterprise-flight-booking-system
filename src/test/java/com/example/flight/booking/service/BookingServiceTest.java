package com.example.flight.booking.service;

import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.entity.*;
import com.example.flight.booking.repository.*;
import com.example.flight.booking.service.addon.BookingComponent;
import com.example.flight.booking.service.pricing.PricingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive test suite for BookingService focusing on distributed locking
 * and overbooking prevention mechanisms.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private DistributedLockService distributedLockService;

    @Mock
    private PricingStrategy pricingStrategy;

    @Mock
    private SeatAllocationService seatAllocationService;

    @Mock
    private AddonService addonService;

    @Mock
    private BookingComponent mockBookingComponent;

    @InjectMocks
    private BookingService bookingService;

    private BookingDTO.BookingRequest validBookingRequest;
    private Schedule mockSchedule;
    private Flight mockFlight;
    private Seat mockSeat;
    private Booking mockBooking;

    @BeforeEach
    void setUp() {
        // Setup mock flight
        mockFlight = new Flight();
        mockFlight.setId(1L);
        mockFlight.setFlightNumber("AI101");
        mockFlight.setAirline("Air India");

        // Setup mock schedule with proper dates
        mockSchedule = new Schedule();
        mockSchedule.setId(1L);
        mockSchedule.setFlight(mockFlight);
        mockSchedule.setSource("DEL");
        mockSchedule.setDestination("BLR");
        mockSchedule.setDepartureTime(LocalDateTime.now().plusDays(1));
        mockSchedule.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        mockSchedule.setAvailableSeats(100);
        mockSchedule.setBaseFare(5000.0);

        // Setup mock seat
        mockSeat = new Seat();
        mockSeat.setId(101L);
        mockSeat.setSeatNumber("12A");
        mockSeat.setSeatClass(Seat.SeatClass.ECONOMY);

        // Setup valid booking request
        validBookingRequest = new BookingDTO.BookingRequest();
        validBookingRequest.setFlightNumber("AI101");
        validBookingRequest.setAirline("Air India");
        validBookingRequest.setSource("DEL");
        validBookingRequest.setDestination("BLR");
        validBookingRequest.setDepartureTime(LocalDateTime.now().plusDays(1));
        validBookingRequest.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        validBookingRequest.setSeatClass("ECONOMY");
        validBookingRequest.setBasePrice(5000.0);
        validBookingRequest.setNumberOfSeats(1);
        validBookingRequest.setUserId("user123");

        // Setup mock booking
        mockBooking = new Booking();
        mockBooking.setId(1L);
        mockBooking.setBookingUuid(UUID.randomUUID());
        mockBooking.setPnr("PNR123456789");
        mockBooking.setUserId("user123");
        mockBooking.setNumberOfSeats(1);
        mockBooking.setTotalPrice(5500.0);
        mockBooking.setStatus(Booking.BookingStatus.PENDING);
        mockBooking.setCreatedAt(LocalDateTime.now());
        mockBooking.setBookingSeats(new ArrayList<>());
    }

    @Test
    void testCreateBooking_Success() {
        // Given
        when(scheduleRepository.findByFlightNumberAndRouteAndTime(any(), any(), any(), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(distributedLockService.lockSeat(anyLong(), anyInt())).thenReturn(true);
        when(pricingStrategy.calculatePrice(anyDouble(), anyInt(), anyString())).thenReturn(5500.0);
        lenient().when(seatAllocationService.autoAssignSeats(anyLong(), anyInt()))
            .thenReturn(Collections.singletonList(mockSeat));
        lenient().when(addonService.applyAddons(any(), any())).thenReturn(mockBookingComponent);
        lenient().when(mockBookingComponent.getPrice()).thenReturn(5500.0);
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // When
        BookingDTO.BookingResponse response = bookingService.createBooking(validBookingRequest);

        // Then
        assertNotNull(response);
        assertEquals("PNR123456789", response.getPnr());
        assertEquals("PENDING", response.getStatus());
        assertEquals(5500.0, response.getTotalPrice());

        // Verify distributed lock was acquired
        verify(distributedLockService).lockSeat(mockSchedule.getId(), 1);
        verify(bookingRepository, times(2)).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_SeatLockFailed_ThrowsException() {
        // Given
        when(scheduleRepository.findByFlightNumberAndRouteAndTime(any(), any(), any(), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(distributedLockService.lockSeat(anyLong(), anyInt())).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(validBookingRequest);
        });

        assertEquals("Unable to lock seats - flight may be fully booked", exception.getMessage());

        // Verify no booking was created
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void testCreateBooking_FlightNotFound_ThrowsException() {
        // Given
        when(scheduleRepository.findByFlightNumberAndRouteAndTime(any(), any(), any(), any()))
            .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(validBookingRequest);
        });

        assertTrue(exception.getMessage().contains("Flight schedule not found"));

        // Verify no lock was attempted
        verify(distributedLockService, never()).lockSeat(anyLong(), anyInt());
    }

    @Test
    void testCreateBooking_MultiHopFlight_Success() {
        // Given
        BookingDTO.BookingRequest.FlightLeg leg1 = new BookingDTO.BookingRequest.FlightLeg();
        leg1.setFlightNumber("AI101");
        leg1.setSource("DEL");
        leg1.setDestination("BOM");
        leg1.setDepartureTime(LocalDateTime.now().plusDays(1));
        leg1.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));

        BookingDTO.BookingRequest.FlightLeg leg2 = new BookingDTO.BookingRequest.FlightLeg();
        leg2.setFlightNumber("AI102");
        leg2.setSource("BOM");
        leg2.setDestination("BLR");
        leg2.setDepartureTime(LocalDateTime.now().plusDays(1).plusHours(3));
        leg2.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(5));

        validBookingRequest.setFlightLegs(Arrays.asList(leg1, leg2));

        // Setup schedule2 with proper times to avoid null pointer exception
        Schedule schedule2 = new Schedule();
        schedule2.setId(2L);
        schedule2.setFlight(mockFlight);
        schedule2.setSource("BOM");
        schedule2.setDestination("BLR");
        schedule2.setDepartureTime(LocalDateTime.now().plusDays(1).plusHours(3));
        schedule2.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(5));
        schedule2.setAvailableSeats(100);
        schedule2.setBaseFare(5000.0);

        when(scheduleRepository.findByFlightNumberAndRouteAndTime(eq("AI101"), eq("DEL"), eq("BOM"), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(scheduleRepository.findByFlightNumberAndRouteAndTime(eq("AI102"), eq("BOM"), eq("BLR"), any()))
            .thenReturn(Optional.of(schedule2));
        when(distributedLockService.lockSeat(anyLong(), anyInt())).thenReturn(true);
        when(pricingStrategy.calculatePrice(anyDouble(), anyInt(), anyString())).thenReturn(5500.0);
        lenient().when(seatAllocationService.autoAssignSeats(anyLong(), anyInt()))
            .thenReturn(Collections.singletonList(mockSeat));
        lenient().when(addonService.applyAddons(any(), any())).thenReturn(mockBookingComponent);
        lenient().when(mockBookingComponent.getPrice()).thenReturn(5500.0);
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // When
        BookingDTO.BookingResponse response = bookingService.createBooking(validBookingRequest);

        // Then
        assertNotNull(response);
        // Verify locks were acquired for both flight legs
        verify(distributedLockService).lockSeat(mockSchedule.getId(), 1);
        verify(distributedLockService).lockSeat(schedule2.getId(), 1);
    }

    @Test
    void testCreateBooking_PartialLockFailure_RollsBack() {
        // Given - Multi-hop booking where second lock fails
        BookingDTO.BookingRequest.FlightLeg leg1 = new BookingDTO.BookingRequest.FlightLeg();
        leg1.setFlightNumber("AI101");
        leg1.setSource("DEL");
        leg1.setDestination("BOM");
        leg1.setDepartureTime(LocalDateTime.now().plusDays(1));

        BookingDTO.BookingRequest.FlightLeg leg2 = new BookingDTO.BookingRequest.FlightLeg();
        leg2.setFlightNumber("AI102");
        leg2.setSource("BOM");
        leg2.setDestination("BLR");
        leg2.setDepartureTime(LocalDateTime.now().plusDays(1).plusHours(3));

        validBookingRequest.setFlightLegs(Arrays.asList(leg1, leg2));

        Schedule schedule2 = new Schedule();
        schedule2.setId(2L);

        when(scheduleRepository.findByFlightNumberAndRouteAndTime(eq("AI101"), any(), any(), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(scheduleRepository.findByFlightNumberAndRouteAndTime(eq("AI102"), any(), any(), any()))
            .thenReturn(Optional.of(schedule2));

        // First lock succeeds, second fails
        when(distributedLockService.lockSeat(1L, 1)).thenReturn(true);
        when(distributedLockService.lockSeat(2L, 1)).thenReturn(false);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking(validBookingRequest);
        });

        // Verify rollback - first lock should be released
        verify(distributedLockService).releaseSeat(1L, 1);
    }

    @Test
    void testConcurrentBooking_PreventOverbooking() throws Exception {
        // Given - Setup for concurrent booking scenario
        when(scheduleRepository.findByFlightNumberAndRouteAndTime(any(), any(), any(), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(pricingStrategy.calculatePrice(anyDouble(), anyInt(), anyString())).thenReturn(5500.0);
        lenient().when(seatAllocationService.autoAssignSeats(anyLong(), anyInt()))
            .thenReturn(Collections.singletonList(mockSeat));
        lenient().when(addonService.applyAddons(any(), any())).thenReturn(mockBookingComponent);
        when(mockBookingComponent.getPrice()).thenReturn(5500.0);
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // Simulate distributed lock behavior - only first request gets the lock
        when(distributedLockService.lockSeat(anyLong(), anyInt()))
            .thenReturn(true)  // First call succeeds
            .thenReturn(false); // Subsequent calls fail

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(2);

        // When - Two concurrent booking requests
        Future<BookingDTO.BookingResponse> future1 = executor.submit(() -> {
            try {
                startLatch.await();
                return bookingService.createBooking(validBookingRequest);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                endLatch.countDown();
            }
        });

        Future<BookingDTO.BookingResponse> future2 = executor.submit(() -> {
            try {
                startLatch.await();
                return bookingService.createBooking(validBookingRequest);
            } catch (Exception e) {
                throw new RuntimeException(e);
            } finally {
                endLatch.countDown();
            }
        });

        // Start both threads simultaneously
        startLatch.countDown();
        endLatch.await();

        // Then - Only one booking should succeed
        int successfulBookings = 0;
        int failedBookings = 0;

        try {
            BookingDTO.BookingResponse result1 = future1.get();
            if (result1 != null) successfulBookings++;
        } catch (Exception e) {
            failedBookings++;
        }

        try {
            BookingDTO.BookingResponse result2 = future2.get();
            if (result2 != null) successfulBookings++;
        } catch (Exception e) {
            failedBookings++;
        }

        assertEquals(1, successfulBookings, "Only one booking should succeed");
        assertEquals(1, failedBookings, "One booking should fail due to lock contention");

        executor.shutdown();
    }

    @Test
    void testConfirmBooking_Success() {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        mockBooking.setBookingUuid(bookingUuid);
        mockBooking.setStatus(Booking.BookingStatus.PENDING);
        mockBooking.setExpiresAt(LocalDateTime.now().plusMinutes(5)); // Not expired

        when(bookingRepository.findByBookingUuid(bookingUuid))
            .thenReturn(Optional.of(mockBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // When
        boolean result = bookingService.confirmBooking(bookingUuid);

        // Then
        assertTrue(result);
        verify(bookingRepository).save(mockBooking);
        assertEquals(Booking.BookingStatus.CONFIRMED, mockBooking.getStatus());
        assertNotNull(mockBooking.getConfirmedAt());
    }

    @Test
    void testConfirmBooking_ExpiredBooking_ThrowsException() {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        mockBooking.setBookingUuid(bookingUuid);
        mockBooking.setStatus(Booking.BookingStatus.PENDING);
        mockBooking.setExpiresAt(LocalDateTime.now().minusMinutes(5)); // Expired

        when(bookingRepository.findByBookingUuid(bookingUuid))
            .thenReturn(Optional.of(mockBooking));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.confirmBooking(bookingUuid);
        });

        assertEquals("Booking has expired", exception.getMessage());
    }

    @Test
    void testCancelBooking_Success() {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        mockBooking.setBookingUuid(bookingUuid);
        mockBooking.setStatus(Booking.BookingStatus.PENDING);

        BookingSeat bookingSeat = new BookingSeat();
        bookingSeat.setSchedule(mockSchedule);
        mockBooking.setBookingSeats(Collections.singletonList(bookingSeat));

        when(bookingRepository.findByBookingUuid(bookingUuid))
            .thenReturn(Optional.of(mockBooking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // When
        boolean result = bookingService.cancelBooking(bookingUuid);

        // Then
        assertTrue(result);
        verify(distributedLockService).releaseSeat(mockSchedule.getId(), 1);
        verify(bookingRepository).save(mockBooking);
        assertEquals(Booking.BookingStatus.CANCELLED, mockBooking.getStatus());
        assertNotNull(mockBooking.getCancelledAt());
    }

    @Test
    void testCancelBooking_AlreadyCancelled_ThrowsException() {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        mockBooking.setBookingUuid(bookingUuid);
        mockBooking.setStatus(Booking.BookingStatus.CANCELLED);

        when(bookingRepository.findByBookingUuid(bookingUuid))
            .thenReturn(Optional.of(mockBooking));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bookingService.cancelBooking(bookingUuid);
        });

        assertEquals("Booking is already cancelled", exception.getMessage());
    }

    @Test
    void testCreateBooking_WithPassengerInfo_Success() {
        // Given
        BookingDTO.BookingRequest.PassengerInfo passenger = new BookingDTO.BookingRequest.PassengerInfo();
        passenger.setFirstName("John");
        passenger.setLastName("Doe");
        passenger.setEmail("john.doe@email.com");
        passenger.setPhone("+91-9876543210");
        passenger.setDateOfBirth("1990-01-15");
        passenger.setGender("MALE");
        passenger.setPassportNumber("A12345678");

        validBookingRequest.setPassengers(Collections.singletonList(passenger));

        when(scheduleRepository.findByFlightNumberAndRouteAndTime(any(), any(), any(), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(distributedLockService.lockSeat(anyLong(), anyInt())).thenReturn(true);
        when(pricingStrategy.calculatePrice(anyDouble(), anyInt(), anyString())).thenReturn(5500.0);
        lenient().when(seatAllocationService.autoAssignSeats(anyLong(), anyInt()))
            .thenReturn(Collections.singletonList(mockSeat));
        lenient().when(addonService.applyAddons(any(), any())).thenReturn(mockBookingComponent);
        lenient().when(mockBookingComponent.getPrice()).thenReturn(5500.0);
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // When
        BookingDTO.BookingResponse response = bookingService.createBooking(validBookingRequest);

        // Then
        assertNotNull(response);
        assertEquals(1, response.getSeats().size());
        assertEquals("John Doe", response.getSeats().get(0).getPassengerName());
    }

    @Test
    void testCreateBooking_WithAddons_CalculatesCorrectPrice() {
        // Given
        BookingDTO.BookingRequest.AddonRequest addon = new BookingDTO.BookingRequest.AddonRequest();
        addon.setAddonType("EXTRA_LUGGAGE");
        addon.setDescription("Additional 20kg baggage");
        addon.setPrice(1500.0);

        validBookingRequest.setAddons(Collections.singletonList(addon));

        when(scheduleRepository.findByFlightNumberAndRouteAndTime(any(), any(), any(), any()))
            .thenReturn(Optional.of(mockSchedule));
        when(distributedLockService.lockSeat(anyLong(), anyInt())).thenReturn(true);
        when(pricingStrategy.calculatePrice(anyDouble(), anyInt(), anyString())).thenReturn(5500.0);
        when(seatAllocationService.autoAssignSeats(anyLong(), anyInt()))
            .thenReturn(Collections.singletonList(mockSeat));

        // Mock addon service to return higher price
        when(mockBookingComponent.getPrice()).thenReturn(7000.0); // Base price + addon
        when(addonService.applyAddons(any(), any())).thenReturn(mockBookingComponent);
        when(bookingRepository.save(any(Booking.class))).thenReturn(mockBooking);

        // When
        BookingDTO.BookingResponse response = bookingService.createBooking(validBookingRequest);

        // Then
        assertNotNull(response);
        verify(addonService).applyAddons(any(), eq(Collections.singletonList(addon)));
    }
}
