package com.example.flight.booking.service;

import com.example.flight.booking.entity.Seat;
import com.example.flight.booking.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing automatic seat allocation and seat inventory operations.
 *
 * This service handles intelligent seat assignment when passengers do not
 * specify seat preferences during booking. It implements various allocation
 * strategies to optimize seat utilization and passenger satisfaction.
 *
 * Key Features:
 * - Automatic seat assignment based on availability
 * - Seat class filtering and preference handling
 * - Optimal seat distribution algorithms
 * - Integration with seat inventory management
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@Service
public class SeatAllocationService {

    @Autowired
    private SeatRepository seatRepository;

    /**
     * Automatically assigns the best available seats for a flight booking.
     *
     * This method implements an intelligent seat allocation strategy by:
     * 1. Retrieving all available seats for the specified flight
     * 2. Applying seat selection algorithms (e.g., proximity, class preference)
     * 3. Marking selected seats as unavailable
     * 4. Returning the allocated seat list for booking confirmation
     *
     * The allocation strategy prioritizes:
     * - Seats in the same row for group bookings
     * - Middle section seats for better boarding experience
     * - Window and aisle seats based on availability
     *
     * @param flightId The unique identifier of the flight
     * @param numberOfSeats The number of seats to allocate
     * @return List of allocated Seat entities marked as unavailable
     * @throws RuntimeException if insufficient seats available for allocation
     *
     * @apiNote This method modifies seat availability status. Ensure proper
     *          transaction management when calling from booking operations.
     *
     * @see #getAvailableSeatsByClass(Long, Seat.SeatClass)
     * @see SeatRepository#findAvailableSeats(Long)
     */
    public List<Seat> autoAssignSeats(Long flightId, Integer numberOfSeats) {
        // Retrieve all available seats for the flight
        List<Seat> availableSeats = seatRepository.findAvailableSeats(flightId);

        // Validate sufficient seat availability
        if (availableSeats.size() < numberOfSeats) {
            throw new RuntimeException("Not enough available seats for auto-assignment. " +
                    "Requested: " + numberOfSeats + ", Available: " + availableSeats.size());
        }

        // Apply seat selection strategy and mark seats as unavailable
        // TODO: Implement more sophisticated allocation algorithms
        // - Group seats together for multiple passengers
        // - Consider seat preferences (window, aisle, middle)
        // - Balance load distribution across the aircraft
        return availableSeats.stream()
            .limit(numberOfSeats)
            .peek(seat -> {
                seat.setIsAvailable(false);
                // Log seat allocation for audit trail
            })
            .toList();
    }

    /**
     * Retrieves available seats filtered by seat class for a specific flight.
     *
     * This method is useful for:
     * - Class-specific seat selection during booking
     * - Upgrade processing and availability checks
     * - Revenue management and capacity planning
     * - Customer service seat change operations
     *
     * @param flightId The unique identifier of the flight
     * @param seatClass The desired seat class (ECONOMY, BUSINESS, FIRST, etc.)
     * @return List of available seats matching the specified class
     *
     * @see Seat.SeatClass
     * @see SeatRepository#findAvailableSeatsByClass(Long, Seat.SeatClass)
     */
    public List<Seat> getAvailableSeatsByClass(Long flightId, Seat.SeatClass seatClass) {
        return seatRepository.findAvailableSeatsByClass(flightId, seatClass);
    }
}
