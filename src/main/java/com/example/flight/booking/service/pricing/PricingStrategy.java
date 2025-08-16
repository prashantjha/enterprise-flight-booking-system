package com.example.flight.booking.service.pricing;

/**
 * Strategy interface for implementing different pricing algorithms in flight booking.
 *
 * This interface defines the contract for pricing strategies that can be used
 * to calculate flight prices based on various factors such as seat class,
 * demand, seasonal variations, and promotional offers.
 *
 * The Strategy pattern allows the booking system to:
 * - Switch between different pricing algorithms at runtime
 * - Add new pricing strategies without modifying existing code
 * - A/B test different pricing models
 * - Apply region-specific or airline-specific pricing rules
 *
 * Common implementations include:
 * - Dynamic Pricing: Adjusts prices based on demand and availability
 * - Fixed Pricing: Uses static multipliers for different seat classes
 * - Promotional Pricing: Applies discounts and special offers
 * - Seasonal Pricing: Adjusts rates based on travel seasons
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 *
 * @see DynamicPricingStrategy
 * @see FixedPricingStrategy
 */
public interface PricingStrategy {

    /**
     * Calculates the total price for a flight booking based on the pricing strategy.
     *
     * This method implements the core pricing algorithm for the specific strategy,
     * taking into account base fare, number of seats, seat class preferences,
     * and any strategy-specific factors like demand or promotional rules.
     *
     * @param basePrice The base fare for the flight without any modifications
     * @param numberOfSeats The number of seats being booked
     * @param seatClass The requested seat class (ECONOMY, BUSINESS, FIRST, etc.)
     * @return The calculated total price including all applicable modifications
     *
     * @apiNote Implementations should handle null or invalid seatClass gracefully
     *          by defaulting to ECONOMY class pricing
     *
     * @example
     * <pre>
     * // Dynamic pricing with 20% demand surge
     * double price = strategy.calculatePrice(1000.0, 2, "BUSINESS");
     * // Result: 1000 * 2.5 (business multiplier) * 1.2 (demand) * 2 (seats) = 6000
     * </pre>
     */
    double calculatePrice(double basePrice, int numberOfSeats, String seatClass);
}
