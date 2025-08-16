package com.example.flight.booking.service;

import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.dto.FlightSearchDTO;
import com.example.flight.booking.entity.*;
import com.example.flight.booking.repository.*;
import com.example.flight.booking.service.addon.BaseBooking;
import com.example.flight.booking.service.addon.BookingComponent;
import com.example.flight.booking.service.pricing.PricingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Core service class for managing flight booking operations.
 *
 * This service implements the complete booking lifecycle including flight search,
 * seat allocation, payment processing, and booking management. It utilizes
 * Redis distributed locking to prevent overbooking scenarios and supports
 * multi-hop flights with connecting flights.
 *
 * Key Features:
 * - Redis-based distributed locking for concurrency control
 * - Multi-hop flight booking with connecting flights
 * - Dynamic pricing using Strategy pattern
 * - Addon services using Decorator pattern
 * - Automatic seat assignment when not specified
 * - 10-minute booking expiration with automatic cleanup
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@Service
@Slf4j
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private DistributedLockService distributedLockService;

    @Autowired
    @Qualifier("dynamicPricing")
    private PricingStrategy pricingStrategy;

    @Autowired
    private SeatAllocationService seatAllocationService;

    @Autowired
    private AddonService addonService;

    /**
     * In-memory cache for flight search results.
     * In production, this should be replaced with Redis cache for scalability.
     */
    private final Map<UUID, FlightSearchDTO.FlightSearchResult> searchResultCache = new ConcurrentHashMap<>();

    /**
     * Searches for available flights based on the provided search criteria.
     *
     * This method performs comprehensive flight search including:
     * - Direct flights matching the specified route
     * - Connecting flights with multiple hops
     * - Dynamic pricing calculation based on demand and seat class
     * - Result sorting by price or departure time
     * - Search result caching for subsequent booking operations
     *
     * @param request The flight search request containing route, timing, and preferences
     * @return List of available flight search results with pricing and schedule details
     *
     * @see PricingStrategy#calculatePrice(double, int, String)
     * @see ScheduleRepository#findFlightsByRoute(String, String, LocalDateTime, Integer)
     */
    public List<FlightSearchDTO.FlightSearchResult> searchFlights(FlightSearchDTO.FlightSearchRequest request) {
        log.info("Searching flights from {} to {} on {}", request.getSource(),
                request.getDestination(), request.getDepartureTime());

        // Find direct flights matching the route
        List<Schedule> schedules = scheduleRepository.findFlightsByRoute(
            request.getSource(),
            request.getDestination(),
            request.getDepartureTime(),
            request.getNumberOfSeats()
        );

        // Search for connecting flights with multiple hops
        List<Schedule> connectingFlights = scheduleRepository.findFlightsByRouteWithHops(
            request.getSource(),
            request.getDestination(),
            request.getDepartureTime(),
            request.getNumberOfSeats()
        );

        // Combine direct and connecting flights
        schedules.addAll(connectingFlights);

        // Convert schedule entities to search result DTOs
        List<FlightSearchDTO.FlightSearchResult> results = schedules.stream()
            .map(schedule -> convertToSearchResult(schedule, request))
            .collect(Collectors.toList());

        // Cache search results for booking operations
        results.forEach(result -> {
            searchResultCache.put(result.getUuid(), result);
            log.debug("Cached search result with UUID: {}", result.getUuid());
        });

        // Apply sorting based on user preference
        if (Boolean.TRUE.equals(request.getSortByPrice())) {
            results.sort(Comparator.comparing(FlightSearchDTO.FlightSearchResult::getPrice));
            log.debug("Sorted {} results by price", results.size());
        }

        log.info("Found {} flight options for route {} -> {}",
                results.size(), request.getSource(), request.getDestination());

        return results;
    }

    /**
     * Creates a new flight booking with distributed locking and seat allocation.
     *
     * This method handles the complete booking creation process:
     * 1. Validates the cached flight search result
     * 2. Acquires distributed locks on seats to prevent overbooking
     * 3. Creates booking entity with PNR and expiration timer
     * 4. Handles seat selection or auto-assignment
     * 5. Applies selected addons using decorator pattern
     * 6. Persists booking with 10-minute expiration
     *
     * @param request The booking request containing flight details and preferences
     * @return BookingResponse with PNR, UUID, and booking details
     * @throws RuntimeException if search result not found, seats cannot be locked, or booking fails
     *
     * @see DistributedLockService#lockSeat(Long, Integer)
     * @see AddonService#applyAddons(BookingComponent, List)
     */
    @Transactional
    public BookingDTO.BookingResponse createBooking(BookingDTO.BookingRequest request) {
        log.info("Creating booking for flight search UUID: {}", request.getFlightSearchUuid());

        // Validate cached search result
        FlightSearchDTO.FlightSearchResult searchResult = searchResultCache.get(request.getFlightSearchUuid());
        if (searchResult == null) {
            throw new RuntimeException("Flight search result not found or expired");
        }

        // Acquire distributed locks on seats for all flight segments
        List<Schedule> schedules = getSchedulesFromSearchResult(searchResult);

        for (Schedule schedule : schedules) {
            boolean seatsLocked = distributedLockService.lockSeat(schedule.getId(),
                                                        searchResult.getSchedules().size());
            if (!seatsLocked) {
                // Rollback any previously acquired locks
                rollbackSeatLocks(schedules, schedule);
                throw new RuntimeException("Unable to lock seats - flight may be fully booked");
            }
        }

        try {
            // Create the core booking entity
            Booking booking = createBookingEntity(request, searchResult);

            // Handle seat selection or auto-assignment
            List<BookingSeat> bookingSeats = handleSeatSelection(request, booking, schedules);

            // Apply selected addons using decorator pattern
            BookingComponent bookingWithAddons = applyAddons(request, booking.getTotalPrice(),
                                                           "Flight Booking");

            // Update final price including addons
            booking.setTotalPrice(bookingWithAddons.getPrice());

            // Persist booking to database
            booking = bookingRepository.save(booking);

            // Set expiration timer (10 minutes from creation)
            booking.setExpiresAt(LocalDateTime.now().plusMinutes(10));
            bookingRepository.save(booking);

            log.info("Successfully created booking {} with PNR: {}",
                    booking.getBookingUuid(), booking.getPnr());

            return convertToBookingResponse(booking, bookingSeats);

        } catch (Exception e) {
            // Release all acquired seat locks on failure
            for (Schedule schedule : schedules) {
                distributedLockService.releaseSeat(schedule.getId(),
                                                 searchResult.getSchedules().size());
            }
            log.error("Booking creation failed, released all locks: {}", e.getMessage());
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }
    }

    /**
     * Converts a Schedule entity to FlightSearchResult DTO with pricing calculation.
     *
     * @param schedule The flight schedule entity
     * @param request The original search request for pricing context
     * @return FlightSearchResult DTO with calculated pricing and schedule details
     */
    private FlightSearchDTO.FlightSearchResult convertToSearchResult(Schedule schedule, FlightSearchDTO.FlightSearchRequest request) {
        FlightSearchDTO.FlightSearchResult result = new FlightSearchDTO.FlightSearchResult();
        result.setUuid(UUID.randomUUID());
        result.setFlightNumber(schedule.getFlight().getFlightNumber());
        result.setAirline(schedule.getFlight().getAirline());
        result.setDepartureTime(schedule.getDepartureTime());
        result.setArrivalTime(schedule.getArrivalTime());

        // Calculate price using strategy pattern
        double price = pricingStrategy.calculatePrice(
            schedule.getBaseFare(),
            request.getNumberOfSeats(),
            request.getSeatClass()
        );
        result.setPrice(price);

        // Set hop information
        List<Hop> hops = schedule.getHops();
        result.setNumberOfHops(hops.size());

        List<FlightSearchDTO.FlightSearchResult.ScheduleInfo> scheduleInfos = new ArrayList<>();
        scheduleInfos.add(new FlightSearchDTO.FlightSearchResult.ScheduleInfo(
            schedule.getId(),
            schedule.getSource(),
            schedule.getDestination(),
            schedule.getDepartureTime(),
            schedule.getArrivalTime(),
            schedule.getAvailableSeats()
        ));

        result.setSchedules(scheduleInfos);
        return result;
    }

    /**
     * Creates a new Booking entity from the request and search result.
     *
     * @param request The booking request
     * @param searchResult The cached search result
     * @return New Booking entity with generated PNR and UUID
     */
    private Booking createBookingEntity(BookingDTO.BookingRequest request, FlightSearchDTO.FlightSearchResult searchResult) {
        Booking booking = new Booking();
        booking.setBookingUuid(UUID.randomUUID());
        booking.setPnr(generatePNR());
        booking.setUserId(request.getUserId());
        booking.setNumberOfSeats(searchResult.getSchedules().size());
        booking.setTotalPrice(searchResult.getPrice());
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        return booking;
    }

    /**
     * Handles seat selection or auto-assignment for the booking.
     *
     * @param request The booking request with optional seat preferences
     * @param booking The booking entity
     * @param schedules The flight schedules for seat allocation
     * @return List of BookingSeat entities
     */
    private List<BookingSeat> handleSeatSelection(BookingDTO.BookingRequest request, Booking booking,
                                                 List<Schedule> schedules) {
        List<BookingSeat> bookingSeats = new ArrayList<>();

        for (Schedule schedule : schedules) {
            if (request.getSelectedSeatIds() != null && !request.getSelectedSeatIds().isEmpty()) {
                // User selected specific seats
                for (Long seatId : request.getSelectedSeatIds()) {
                    Seat seat = seatRepository.findById(seatId)
                        .orElseThrow(() -> new RuntimeException("Seat not found"));
                    bookingSeats.add(createBookingSeat(booking, seat, schedule));
                }
            } else {
                // Auto-assign seats
                List<Seat> availableSeats = seatAllocationService.autoAssignSeats(
                    schedule.getFlight().getId(),
                    booking.getNumberOfSeats()
                );
                for (Seat seat : availableSeats) {
                    bookingSeats.add(createBookingSeat(booking, seat, schedule));
                }
            }
        }

        return bookingSeats;
    }

    /**
     * Creates a BookingSeat entity for the given booking, seat, and schedule.
     *
     * @param booking The booking entity
     * @param seat The selected or assigned seat
     * @param schedule The flight schedule
     * @return New BookingSeat entity
     */
    private BookingSeat createBookingSeat(Booking booking, Seat seat, Schedule schedule) {
        BookingSeat bookingSeat = new BookingSeat();
        bookingSeat.setBooking(booking);
        bookingSeat.setSeat(seat);
        bookingSeat.setSchedule(schedule);
        bookingSeat.setPassengerName("Passenger"); // Should come from request
        return bookingSeat;
    }

    /**
     * Applies selected addons to the booking using decorator pattern.
     *
     * @param request The booking request with addon selections
     * @param basePrice The base booking price
     * @param description The base booking description
     * @return BookingComponent with applied addons
     */
    private BookingComponent applyAddons(BookingDTO.BookingRequest request, double basePrice, String description) {
        BookingComponent booking = new BaseBooking(basePrice, description);

        if (request.getAddons() != null) {
            booking = addonService.applyAddons(booking, request.getAddons());
        }

        return booking;
    }

    private List<Schedule> getSchedulesFromSearchResult(FlightSearchDTO.FlightSearchResult searchResult) {
        return searchResult.getSchedules().stream()
            .map(scheduleInfo -> scheduleRepository.findById(scheduleInfo.getScheduleId())
                .orElseThrow(() -> new RuntimeException("Schedule not found")))
            .collect(Collectors.toList());
    }

    private void rollbackSeatLocks(List<Schedule> schedules, Schedule failedSchedule) {
        for (Schedule schedule : schedules) {
            if (schedule.getId().equals(failedSchedule.getId())) {
                break;
            }
            distributedLockService.releaseSeat(schedule.getId(), 1);
        }
    }

    private BookingDTO.BookingResponse convertToBookingResponse(Booking booking, List<BookingSeat> seats) {
        BookingDTO.BookingResponse response = new BookingDTO.BookingResponse();
        response.setPnr(booking.getPnr());
        response.setBookingUuid(booking.getBookingUuid());
        response.setStatus(booking.getStatus().toString());
        response.setTotalPrice(booking.getTotalPrice());

        // Convert seats to response format
        List<BookingDTO.BookingResponse.SeatInfo> seatInfos = seats.stream()
            .map(seat -> new BookingDTO.BookingResponse.SeatInfo(
                seat.getSeat().getSeatNumber(),
                seat.getSeat().getSeatClass().toString(),
                seat.getPassengerName()
            ))
            .collect(Collectors.toList());
        response.setSeats(seatInfos);

        return response;
    }

    private String generatePNR() {
        return "PNR" + System.currentTimeMillis() + (int)(Math.random() * 1000);
    }

    public BookingDTO.BookingResponse getBookingByUuid(UUID bookingUuid) {
        Booking booking = bookingRepository.findByBookingUuid(bookingUuid)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Get booking seats
        List<BookingSeat> bookingSeats = booking.getBookingSeats();

        return convertToBookingResponse(booking, bookingSeats);
    }

    @Transactional
    public boolean confirmBooking(UUID bookingUuid) {
        Booking booking = bookingRepository.findByBookingUuid(bookingUuid)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.PENDING) {
            throw new RuntimeException("Booking cannot be confirmed - invalid status");
        }

        if (LocalDateTime.now().isAfter(booking.getExpiresAt())) {
            // Booking expired, release seats and mark as expired
            expireBooking(booking);
            throw new RuntimeException("Booking has expired");
        }

        // Process payment (simplified)
        boolean paymentSuccess = processPayment(booking);

        if (paymentSuccess) {
            booking.setStatus(Booking.BookingStatus.CONFIRMED);
            booking.setConfirmedAt(LocalDateTime.now());
            bookingRepository.save(booking);

            // Send notification (can be async)
            sendBookingConfirmationNotification(booking);

            return true;
        } else {
            // Release seats on payment failure
            releaseSeatLocks(booking);
            booking.setStatus(Booking.BookingStatus.FAILED);
            bookingRepository.save(booking);
            return false;
        }
    }

    @Transactional
    public boolean cancelBooking(UUID bookingUuid) {
        Booking booking = bookingRepository.findByBookingUuid(bookingUuid)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            return true; // Already cancelled
        }

        if (booking.getStatus() == Booking.BookingStatus.CONFIRMED) {
            // Handle confirmed booking cancellation (refund logic)
            processRefund(booking);
        }

        // Release seats
        releaseSeatLocks(booking);

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        sendBookingCancellationNotification(booking);

        return true;
    }

    private void expireBooking(Booking booking) {
        releaseSeatLocks(booking);
        booking.setStatus(Booking.BookingStatus.EXPIRED);
        bookingRepository.save(booking);
    }

    private void releaseSeatLocks(Booking booking) {
        for (BookingHop bookingHop : booking.getBookingHops()) {
            distributedLockService.releaseSeat(
                bookingHop.getHop().getSchedule().getId(),
                booking.getNumberOfSeats()
            );
        }
    }

    private boolean processPayment(Booking booking) {
        // Simplified payment processing
        log.info("Processing payment for booking: {} amount: {}",
                booking.getPnr(), booking.getTotalPrice());

        // In real implementation, integrate with payment gateway
        // For now, simulate success/failure
        return Math.random() > 0.1; // 90% success rate
    }

    private void processRefund(Booking booking) {
        log.info("Processing refund for booking: {} amount: {}",
                booking.getPnr(), booking.getTotalPrice());
        // Implement refund logic
    }

    private void sendBookingConfirmationNotification(Booking booking) {
        log.info("Sending confirmation notification for booking: {}", booking.getPnr());
        // Implement notification service integration
    }

    private void sendBookingCancellationNotification(Booking booking) {
        log.info("Sending cancellation notification for booking: {}", booking.getPnr());
        // Implement notification service integration
    }
}
