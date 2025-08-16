package com.example.flight.booking.controller;

import com.example.flight.booking.dto.FlightSearchDTO;
import com.example.flight.booking.service.BookingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for flight search operations.
 *
 * This controller provides endpoints for searching flights based on various criteria
 * including source, destination, travel dates, number of passengers, and preferences
 * for direct flights vs connecting flights with multiple hops.
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@RestController
@RequestMapping("/api/v1/flights")
@Slf4j
public class FlightSearchController {

    @Autowired
    private BookingService bookingService;

    /**
     * Searches for available flights based on the provided search criteria.
     *
     * This endpoint performs comprehensive flight search by:
     * - Finding direct flights matching the route
     * - Searching for connecting flights with multiple hops
     * - Applying dynamic pricing based on seat class and demand
     * - Sorting results by price or number of hops as requested
     * - Caching search results for subsequent booking operations
     *
     * @param source The departure city/airport code (e.g., "DEL", "NYC")
     * @param destination The arrival city/airport code (e.g., "BLR", "LAX")
     * @param time The departure date and time in ISO format (e.g., "2024-12-25T10:00:00")
     * @param numberOfSeats The number of seats required (default: 1)
     * @param sortByPrice Optional flag to sort results by price (true) or departure time (false)
     * @param maxHops Optional maximum number of connecting flights allowed
     * @param seatClass Optional preferred seat class ("ECONOMY", "BUSINESS", "FIRST")
     *
     * @return ResponseEntity containing list of available flight search results with pricing,
     *         schedules, and hop information
     *
     * @apiNote Search results are cached temporarily for booking operations.
     *          Multi-hop flights include connecting flight details and total journey time.
     *
     * @see BookingService#searchFlights(FlightSearchDTO.FlightSearchRequest)
     *
     * @example
     * GET /api/v1/flights/search?source=DEL&destination=BLR&time=2024-12-25T10:00:00&numberOfSeats=2&sortByPrice=true
     */
    @GetMapping("/search")
    public ResponseEntity<List<FlightSearchDTO.FlightSearchResult>> searchFlights(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String time,
            @RequestParam(defaultValue = "1") Integer numberOfSeats,
            @RequestParam(required = false) Boolean sortByPrice,
            @RequestParam(required = false) Integer maxHops,
            @RequestParam(required = false) String seatClass) {

        log.info("Flight search request: {} to {} on {} for {} passengers",
                source, destination, time, numberOfSeats);

        // Build search request object from query parameters
        FlightSearchDTO.FlightSearchRequest request = new FlightSearchDTO.FlightSearchRequest();
        request.setSource(source);
        request.setDestination(destination);
        request.setDepartureTime(java.time.LocalDateTime.parse(time));
        request.setNumberOfSeats(numberOfSeats);
        request.setSortByPrice(sortByPrice);
        request.setMaxHops(maxHops);
        request.setSeatClass(seatClass);

        // Perform flight search through service layer
        List<FlightSearchDTO.FlightSearchResult> results = bookingService.searchFlights(request);

        log.info("Found {} flight options for route {} -> {}",
                results.size(), source, destination);

        return ResponseEntity.ok(results);
    }
}
