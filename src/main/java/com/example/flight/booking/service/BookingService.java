package com.example.flight.booking.service;

import com.example.flight.booking.dto.BookingDTO;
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
import java.util.stream.Collectors;

/**
 * Core service class for managing flight booking operations.
 *
 * This service implements the complete booking lifecycle including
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
    private DistributedLockService distributedLockService;

    @Autowired
    @Qualifier("dynamicPricing")
    private PricingStrategy pricingStrategy;

    @Autowired
    private SeatAllocationService seatAllocationService;

    @Autowired
    private AddonService addonService;

    /**
     * Creates a new flight booking with distributed locking and seat allocation.
     *
     * This method handles the complete booking creation process:
     * 1. Validates flight information from the request
     * 2. Acquires distributed locks on seats to prevent overbooking
     * 3. Creates booking entity with PNR and expiration timer
     * 4. Handles seat selection or auto-assignment
     * 5. Applies selected addons using decorator pattern
     * 6. Persists booking with 10-minute expiration
     *
     * @param request The booking request containing complete flight details and preferences
     * @return BookingResponse with PNR, UUID, and booking details
     * @throws RuntimeException if flight details are invalid, seats cannot be locked, or booking fails
     *
     * @see DistributedLockService#lockSeat(Long, Integer)
     * @see AddonService#applyAddons(BookingComponent, List)
     */
    @Transactional
    public BookingDTO.BookingResponse createBooking(BookingDTO.BookingRequest request) {
        log.info("Creating booking for flight {} from {} to {}",
                 request.getFlightNumber(), request.getSource(), request.getDestination());

        // Validate flight exists and get schedules
        List<Schedule> schedules = validateAndGetSchedules(request);

        // Acquire distributed locks on seats for all flight segments
        for (Schedule schedule : schedules) {
            boolean seatsLocked = distributedLockService.lockSeat(schedule.getId(), request.getNumberOfSeats());
            if (!seatsLocked) {
                // Rollback any previously acquired locks
                rollbackSeatLocks(schedules, schedule, request.getNumberOfSeats());
                throw new RuntimeException("Unable to lock seats - flight may be fully booked");
            }
        }

        try {
            // Create the core booking entity
            Booking booking = createBookingEntity(request);

            // Handle seat selection or auto-assignment
            List<BookingSeat> bookingSeats = handleSeatSelection(request, booking, schedules);

            // Apply selected addons using decorator pattern
            BookingComponent bookingWithAddons = applyAddons(request, booking.getTotalPrice());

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
                distributedLockService.releaseSeat(schedule.getId(), request.getNumberOfSeats());
            }
            log.error("Booking creation failed, released all locks: {}", e.getMessage());
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }
    }

    /**
     * Validates flight information from request and retrieves corresponding schedules.
     *
     * @param request The booking request with flight details
     * @return List of Schedule entities matching the flight information
     * @throws RuntimeException if flight not found or schedules are invalid
     */
    private List<Schedule> validateAndGetSchedules(BookingDTO.BookingRequest request) {
        // For multi-hop flights, process flight legs
        if (request.getFlightLegs() != null && !request.getFlightLegs().isEmpty()) {
            return request.getFlightLegs().stream()
                .map(leg -> findScheduleByFlightDetails(leg.getFlightNumber(), leg.getSource(),
                                                      leg.getDestination(), leg.getDepartureTime()))
                .collect(Collectors.toList());
        } else {
            // Single flight
            Schedule schedule = findScheduleByFlightDetails(request.getFlightNumber(),
                                                          request.getSource(),
                                                          request.getDestination(),
                                                          request.getDepartureTime());
            return Collections.singletonList(schedule);
        }
    }

    /**
     * Finds a schedule by flight details.
     */
    private Schedule findScheduleByFlightDetails(String flightNumber, String source,
                                               String destination, LocalDateTime departureTime) {
        return scheduleRepository.findByFlightNumberAndRouteAndTime(flightNumber, source, destination, departureTime)
            .orElseThrow(() -> new RuntimeException("Flight schedule not found for " + flightNumber));
    }

    /**
     * Creates a new Booking entity from the request.
     *
     * @param request The booking request
     * @return New Booking entity with generated PNR and UUID
     */
    private Booking createBookingEntity(BookingDTO.BookingRequest request) {
        Booking booking = new Booking();
        booking.setBookingUuid(UUID.randomUUID());
        booking.setPnr(generatePNR());
        booking.setUserId(request.getUserId());
        booking.setNumberOfSeats(request.getNumberOfSeats());

        // Calculate total price using base price and pricing strategy
        double calculatedPrice = pricingStrategy.calculatePrice(
            request.getBasePrice(),
            request.getNumberOfSeats(),
            request.getSeatClass()
        );
        booking.setTotalPrice(calculatedPrice);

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

        for (int i = 0; i < schedules.size(); i++) {
            Schedule schedule = schedules.get(i);

            if (request.getSelectedSeatIds() != null && !request.getSelectedSeatIds().isEmpty()) {
                // User selected specific seats
                for (Long seatId : request.getSelectedSeatIds()) {
                    Seat seat = seatRepository.findById(seatId)
                        .orElseThrow(() -> new RuntimeException("Seat not found"));
                    bookingSeats.add(createBookingSeat(booking, seat, schedule,
                                                     getPassengerName(request, i)));
                }
            } else {
                // Auto-assign seats
                List<Seat> availableSeats = seatAllocationService.autoAssignSeats(
                    schedule.getFlight().getId(),
                    request.getNumberOfSeats()
                );
                for (int j = 0; j < availableSeats.size(); j++) {
                    Seat seat = availableSeats.get(j);
                    bookingSeats.add(createBookingSeat(booking, seat, schedule,
                                                     getPassengerName(request, j)));
                }
            }
        }

        return bookingSeats;
    }

    /**
     * Gets passenger name from request or returns default.
     */
    private String getPassengerName(BookingDTO.BookingRequest request, int index) {
        if (request.getPassengers() != null && request.getPassengers().size() > index) {
            BookingDTO.BookingRequest.PassengerInfo passenger = request.getPassengers().get(index);
            return passenger.getFirstName() + " " + passenger.getLastName();
        }
        return "Passenger " + (index + 1);
    }

    /**
     * Creates a BookingSeat entity for the given booking, seat, and schedule.
     *
     * @param booking The booking entity
     * @param seat The selected or assigned seat
     * @param schedule The flight schedule
     * @param passengerName The passenger name
     * @return New BookingSeat entity
     */
    private BookingSeat createBookingSeat(Booking booking, Seat seat, Schedule schedule, String passengerName) {
        BookingSeat bookingSeat = new BookingSeat();
        bookingSeat.setBooking(booking);
        bookingSeat.setSeat(seat);
        bookingSeat.setSchedule(schedule);
        bookingSeat.setPassengerName(passengerName);
        return bookingSeat;
    }

    /**
     * Applies selected addons to the booking using decorator pattern.
     *
     * @param request The booking request with addon selections
     * @param basePrice The base booking price
     * @return BookingComponent with applied addons
     */
    private BookingComponent applyAddons(BookingDTO.BookingRequest request, double basePrice) {
        BookingComponent booking = new BaseBooking(basePrice, "Flight Booking");

        if (request.getAddons() != null) {
            booking = addonService.applyAddons(booking, request.getAddons());
        }

        return booking;
    }

    private void rollbackSeatLocks(List<Schedule> schedules, Schedule failedSchedule, int numberOfSeats) {
        for (Schedule schedule : schedules) {
            if (schedule.getId().equals(failedSchedule.getId())) {
                break;
            }
            distributedLockService.releaseSeat(schedule.getId(), numberOfSeats);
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

        // Convert schedules to response format
        List<BookingDTO.BookingResponse.ScheduleInfo> scheduleInfos = seats.stream()
            .map(seat -> new BookingDTO.BookingResponse.ScheduleInfo(
                seat.getSchedule().getSource(),
                seat.getSchedule().getDestination(),
                seat.getSchedule().getDepartureTime().toString(),
                seat.getSchedule().getArrivalTime().toString()
            ))
            .distinct()
            .collect(Collectors.toList());
        response.setSchedules(scheduleInfos);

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
            throw new RuntimeException("Booking is not in pending status");
        }

        if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Booking has expired");
        }

        // Process payment here (integrate with payment gateway)
        // For now, we'll just mark as confirmed
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setConfirmedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        log.info("Booking {} confirmed successfully", booking.getPnr());
        return true;
    }

    @Transactional
    public boolean cancelBooking(UUID bookingUuid) {
        Booking booking = bookingRepository.findByBookingUuid(bookingUuid)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }

        // Release seat locks
        List<BookingSeat> bookingSeats = booking.getBookingSeats();
        for (BookingSeat bookingSeat : bookingSeats) {
            distributedLockService.releaseSeat(bookingSeat.getSchedule().getId(), 1);
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        bookingRepository.save(booking);

        log.info("Booking {} cancelled successfully", booking.getPnr());
        return true;
    }
}
