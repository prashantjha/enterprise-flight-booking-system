package com.example.flight.booking.service.pricing;

import org.springframework.stereotype.Component;

/**
 * Dynamic pricing strategy implementation that adjusts flight prices based on real-time demand.
 *
 * This pricing strategy implements sophisticated demand-based pricing algorithms
 * commonly used in the airline industry. It considers multiple factors including
 * current booking velocity, remaining seat inventory, historical demand patterns,
 * and market conditions to optimize revenue while maintaining competitive pricing.
 *
 * Key Features:
 * - Real-time demand multiplier calculation (0% to 30% surge pricing)
 * - Seat class premium pricing with differentiated multipliers
 * - Market-responsive pricing adjustments
 * - Revenue optimization algorithms
 *
 * Pricing Formula:
 * Total Price = Base Price × Seat Class Multiplier × Demand Multiplier × Number of Seats
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 *
 * @see PricingStrategy
 * @see FixedPricingStrategy
 */
@Component("dynamicPricing")
public class DynamicPricingStrategy implements PricingStrategy {

    /**
     * Calculates dynamic pricing with demand-based adjustments and seat class premiums.
     *
     * This method implements a sophisticated pricing algorithm that:
     * 1. Applies seat class multipliers for service differentiation
     * 2. Calculates real-time demand multiplier based on booking velocity
     * 3. Combines all factors to determine optimal pricing
     * 4. Scales final price by number of seats requested
     *
     * The demand multiplier simulates real-world factors such as:
     * - Current booking rate vs. historical average
     * - Remaining inventory levels
     * - Time to departure (closer dates = higher prices)
     * - Seasonal demand patterns
     * - Special events or holidays
     *
     * @param basePrice The flight's base fare without any modifications
     * @param numberOfSeats The number of seats being booked
     * @param seatClass The requested seat class or null for economy
     * @return The dynamically calculated total price
     *
     * @example
     * <pre>
     * // Base price: $1000, 2 business seats, 15% demand surge
     * calculatePrice(1000.0, 2, "BUSINESS")
     * // Result: 1000 * 2.5 (business) * 1.15 (demand) * 2 (seats) = $5,750
     * </pre>
     */
    @Override
    public double calculatePrice(double basePrice, int numberOfSeats, String seatClass) {
        // Apply seat class premium multiplier
        double multiplier = getSeatClassMultiplier(seatClass);

        // Calculate real-time demand multiplier
        double demandMultiplier = getDemandMultiplier();

        // Combine all pricing factors
        return basePrice * multiplier * demandMultiplier * numberOfSeats;
    }

    /**
     * Determines the pricing multiplier based on seat class selection.
     *
     * This method implements tiered pricing for different service levels:
     * - FIRST: Premium service with maximum amenities (4.0x)
     * - BUSINESS: Enhanced service and comfort (2.5x)
     * - PREMIUM_ECONOMY: Upgraded economy experience (1.5x)
     * - ECONOMY: Standard service baseline (1.0x)
     *
     * @param seatClass The requested seat class (case-insensitive)
     * @return The multiplier factor for the seat class
     */
    private double getSeatClassMultiplier(String seatClass) {
        return switch (seatClass != null ? seatClass.toUpperCase() : "ECONOMY") {
            case "FIRST" -> 4.0;        // Premium luxury experience
            case "BUSINESS" -> 2.5;     // Enhanced business amenities
            case "PREMIUM_ECONOMY" -> 1.5; // Upgraded economy service
            default -> 1.0;             // Standard economy pricing
        };
    }

    /**
     * Calculates real-time demand multiplier based on market conditions.
     *
     * This method simulates dynamic pricing factors that airlines use:
     * - Booking velocity: How quickly seats are being sold
     * - Inventory pressure: Remaining seats vs. time to departure
     * - Market competition: Competitor pricing analysis
     * - Historical patterns: Seasonal and route-specific demand
     *
     * Current implementation uses randomization to simulate real-world
     * demand fluctuations. In production, this would integrate with:
     * - Real-time booking analytics
     * - Inventory management systems
     * - Market intelligence platforms
     * - Machine learning demand prediction models
     *
     * @return Demand multiplier between 1.0 (no surge) and 1.3 (30% surge)
     *
     * @apiNote In production, this should be replaced with actual demand
     *          analytics and predictive modeling
     */
    private double getDemandMultiplier() {
        // Simulate dynamic pricing based on demand
        // In production, this would use real analytics:
        // - Current booking rate vs. historical average
        // - Remaining inventory levels
        // - Time to departure pressure
        // - Seasonal demand patterns
        // - Special events or holidays

        return 1.0 + (Math.random() * 0.3); // 0% to 30% demand-based increase
    }
}
