package com.example.flight.booking.service.pricing;

import org.springframework.stereotype.Component;

/**
 * Fixed pricing strategy implementation that uses static multipliers for seat classes.
 *
 * This pricing strategy provides predictable, consistent pricing without demand-based
 * fluctuations. It's ideal for scenarios requiring transparent pricing, budget airlines,
 * or regions with regulated fare structures. The strategy applies fixed multipliers
 * based solely on seat class selection.
 *
 * Key Features:
 * - Predictable pricing without surge variations
 * - Simple seat class-based multipliers
 * - Transparent fare calculation
 * - Suitable for budget carriers and regulated markets
 *
 * Pricing Formula:
 * Total Price = Base Price × Seat Class Multiplier × Number of Seats
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 *
 * @see PricingStrategy
 * @see DynamicPricingStrategy
 */
@Component("fixedPricing")
public class FixedPricingStrategy implements PricingStrategy {

    /**
     * Calculates fixed pricing using static seat class multipliers.
     *
     * This method implements straightforward pricing logic without
     * demand-based adjustments or market fluctuations. It provides
     * consistent, predictable pricing that customers can rely on.
     *
     * @param basePrice The flight's base fare
     * @param numberOfSeats The number of seats being booked
     * @param seatClass The requested seat class
     * @return The calculated total price using fixed multipliers
     *
     * @example
     * <pre>
     * // Base price: $1000, 2 business seats, fixed pricing
     * calculatePrice(1000.0, 2, "BUSINESS")
     * // Result: 1000 * 2.2 (business) * 2 (seats) = $4,400
     * </pre>
     */
    @Override
    public double calculatePrice(double basePrice, int numberOfSeats, String seatClass) {
        double multiplier = getSeatClassMultiplier(seatClass);
        return basePrice * multiplier * numberOfSeats;
    }

    /**
     * Returns fixed multipliers for different seat classes.
     *
     * Fixed multiplier structure:
     * - FIRST: Premium service (3.5x)
     * - BUSINESS: Enhanced service (2.2x)
     * - PREMIUM_ECONOMY: Upgraded economy (1.4x)
     * - ECONOMY: Standard service (1.0x)
     *
     * @param seatClass The requested seat class
     * @return The fixed multiplier for the seat class
     */
    private double getSeatClassMultiplier(String seatClass) {
        return switch (seatClass != null ? seatClass.toUpperCase() : "ECONOMY") {
            case "FIRST" -> 3.5;
            case "BUSINESS" -> 2.2;
            case "PREMIUM_ECONOMY" -> 1.4;
            default -> 1.0;
        };
    }
}
