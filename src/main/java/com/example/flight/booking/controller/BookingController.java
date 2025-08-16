package com.example.flight.booking.controller;

import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.service.BookingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

/**
 * REST Controller for managing flight booking operations.
 *
 * This controller provides endpoints for creating, retrieving, confirming,
 * and canceling flight bookings. It handles the complete booking lifecycle
 * from initial booking creation through payment confirmation.
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@RestController
@RequestMapping("/api/v1/bookings")
@Slf4j
public class BookingController {

    @Autowired
    private BookingService bookingService;

    /**
     * Creates a new flight booking based on the provided booking request.
     *
     * This endpoint initiates the booking process by:
     * - Validating the flight details provided in the request
     * - Locking seats using Redis distributed locks
     * - Handling seat selection or auto-assignment
     * - Applying selected addons using decorator pattern
     * - Setting up 10-minute booking expiration timer
     *
     * @param request The booking request containing complete flight details, passenger info,
     *                seat preferences, and payment information
     * @return ResponseEntity containing the booking response with PNR, UUID, and booking details
     * @throws RuntimeException if flight details are invalid, seats cannot be locked,
     *                         or booking creation fails
     *
     * @apiNote The booking will expire in 10 minutes if not confirmed via payment
     * @see BookingService#createBooking(BookingDTO.BookingRequest)
     */
    @PostMapping
    public ResponseEntity<BookingDTO.BookingResponse> createBooking(@Valid @RequestBody BookingDTO.BookingRequest request) {
        log.info("Creating booking for flight {} from {} to {}",
                 request.getFlightNumber(), request.getSource(), request.getDestination());

        try {
            // Delegate booking creation to service layer
            BookingDTO.BookingResponse response = bookingService.createBooking(request);
            log.info("Successfully created booking with PNR: {}", response.getPnr());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Booking creation failed for flight {}: {}",
                     request.getFlightNumber(), e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Retrieves booking details by booking UUID.
     *
     * This endpoint allows clients to fetch complete booking information
     * including seat assignments, addon details, and current status.
     *
     * @param bookingUuid The unique identifier of the booking to retrieve
     * @return ResponseEntity containing complete booking details
     * @throws RuntimeException if booking is not found
     *
     * @see BookingService#getBookingByUuid(UUID)
     */
    @GetMapping("/{bookingUuid}")
    public ResponseEntity<BookingDTO.BookingResponse> getBooking(@PathVariable UUID bookingUuid) {
        log.info("Retrieving booking with UUID: {}", bookingUuid);

        try {
            // Fetch booking details from service
            BookingDTO.BookingResponse response = bookingService.getBookingByUuid(bookingUuid);
            log.debug("Successfully retrieved booking: {}", response.getPnr());
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Booking retrieval failed for UUID {}: {}", bookingUuid, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Confirms a pending booking and processes payment.
     *
     * This endpoint finalizes the booking by:
     * - Validating booking status and expiration
     * - Processing payment through payment gateway
     * - Permanently allocating seats
     * - Sending confirmation notifications
     *
     * @param bookingUuid The unique identifier of the booking to confirm
     * @return ResponseEntity with success message or error details
     * @throws RuntimeException if booking is not found, expired, already confirmed,
     *                         or payment processing fails
     *
     * @apiNote Once confirmed, the booking cannot be modified and seats are permanently allocated
     * @see BookingService#confirmBooking(UUID)
     */
    @PostMapping("/{bookingUuid}/confirm")
    public ResponseEntity<String> confirmBooking(@PathVariable UUID bookingUuid) {
        log.info("Confirming booking with UUID: {}", bookingUuid);

        try {
            // Attempt to confirm the booking with payment processing
            boolean confirmed = bookingService.confirmBooking(bookingUuid);
            if (confirmed) {
                log.info("Successfully confirmed booking: {}", bookingUuid);
                return ResponseEntity.ok("Booking confirmed successfully");
            } else {
                log.warn("Booking confirmation failed for UUID: {}", bookingUuid);
                return ResponseEntity.badRequest().body("Booking confirmation failed");
            }
        } catch (RuntimeException e) {
            log.error("Booking confirmation failed for UUID {}: {}", bookingUuid, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Cancels an existing booking and releases allocated resources.
     *
     * This endpoint handles booking cancellation by:
     * - Releasing locked seats back to inventory
     * - Processing refunds for confirmed bookings
     * - Updating booking status to cancelled
     * - Sending cancellation notifications
     *
     * @param bookingUuid The unique identifier of the booking to cancel
     * @return ResponseEntity with success message or error details
     * @throws RuntimeException if booking is not found or cancellation fails
     *
     * @apiNote Confirmed bookings may be subject to cancellation fees and refund policies
     * @see BookingService#cancelBooking(UUID)
     */
    @PostMapping("/{bookingUuid}/cancel")
    public ResponseEntity<String> cancelBooking(@PathVariable UUID bookingUuid) {
        log.info("Cancelling booking with UUID: {}", bookingUuid);

        try {
            // Process booking cancellation
            boolean cancelled = bookingService.cancelBooking(bookingUuid);
            if (cancelled) {
                log.info("Successfully cancelled booking: {}", bookingUuid);
                return ResponseEntity.ok("Booking cancelled successfully");
            } else {
                log.warn("Booking cancellation failed for UUID: {}", bookingUuid);
                return ResponseEntity.badRequest().body("Booking cancellation failed");
            }
        } catch (RuntimeException e) {
            log.error("Booking cancellation failed for UUID {}: {}", bookingUuid, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
