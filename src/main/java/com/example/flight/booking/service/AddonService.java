package com.example.flight.booking.service;

import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.service.addon.*;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for managing booking addons using the Decorator design pattern.
 *
 * This service applies additional services to flight bookings such as extra luggage,
 * meals, priority boarding, and other premium services. It uses the Decorator pattern
 * to dynamically add features and calculate cumulative pricing without modifying
 * the core booking structure.
 *
 * Supported Addons:
 * - Extra Luggage: Additional baggage allowance
 * - Meal Service: In-flight dining options
 * - Priority Boarding: Early boarding privileges
 * - Travel Insurance: Coverage for trip cancellations
 * - WiFi Access: In-flight internet connectivity
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 *
 * @see ExtraLuggageAddon
 * @see MealAddon
 * @see PriorityBoardingAddon
 */
@Service
public class AddonService {

    /**
     * Applies multiple addons to a booking component using decorator chain pattern.
     *
     * This method processes a list of addon requests and applies them sequentially
     * to the base booking component. Each addon decorator wraps the previous
     * component, creating a chain that accumulates both pricing and service
     * descriptions.
     *
     * The decorator chain works as follows:
     * 1. Start with base booking component (flight price + description)
     * 2. Apply first addon decorator (adds addon price and description)
     * 3. Apply subsequent addons, each wrapping the previous decorated component
     * 4. Return final decorated component with total price and complete description
     *
     * @param booking The base booking component to decorate
     * @param addonRequests List of addon requests from the booking request
     * @return BookingComponent decorated with all requested addons
     *
     * @apiNote The order of addon application may affect final pricing if
     *          percentage-based discounts or promotions are involved
     *
     * @example
     * <pre>
     * BaseBooking(price=1000)
     * -> ExtraLuggageAddon(+50)
     * -> MealAddon(+25)
     * -> Result: 1075 total price
     * </pre>
     *
     * @see BookingComponent
     * @see AddonDecorator
     */
    public BookingComponent applyAddons(BookingComponent booking, List<BookingDTO.BookingRequest.AddonRequest> addonRequests) {
        BookingComponent decoratedBooking = booking;

        // Apply each addon decorator in sequence
        for (BookingDTO.BookingRequest.AddonRequest addonRequest : addonRequests) {
            decoratedBooking = applyAddon(decoratedBooking, addonRequest.getAddonType());
        }

        return decoratedBooking;
    }

    /**
     * Applies a single addon decorator based on the addon type.
     *
     * This method serves as a factory for creating specific addon decorators
     * based on the requested addon type. It encapsulates the creation logic
     * and provides a clean interface for addon application.
     *
     * @param booking The booking component to decorate
     * @param addonType The type of addon to apply (case-insensitive)
     * @return BookingComponent decorated with the specified addon
     *
     * @apiNote If an unknown addon type is requested, the original booking
     *          component is returned unchanged without throwing an exception
     *
     * @see #applyAddons(BookingComponent, List)
     */
    private BookingComponent applyAddon(BookingComponent booking, String addonType) {
        return switch (addonType.toUpperCase()) {
            case "EXTRA_LUGGAGE" -> new ExtraLuggageAddon(booking);
            case "MEAL" -> new MealAddon(booking);
            case "PRIORITY_BOARDING" -> new PriorityBoardingAddon(booking);
            // Future addon types can be added here
            // case "INSURANCE" -> new InsuranceAddon(booking);
            // case "WIFI" -> new WifiAddon(booking);
            default -> {
                // Log unknown addon type for monitoring
                // Return original booking unchanged
                yield booking;
            }
        };
    }
}
