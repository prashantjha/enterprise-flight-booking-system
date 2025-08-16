package com.example.flight.booking.service.addon;

/**
 * Extra luggage addon decorator that adds baggage allowance to bookings.
 *
 * This decorator adds additional luggage capacity to flight bookings,
 * allowing passengers to carry extra baggage beyond the standard allowance.
 * The addon includes pricing calculation and service description updates.
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
public class ExtraLuggageAddon extends AddonDecorator {
    private static final double EXTRA_LUGGAGE_PRICE = 50.0;

    public ExtraLuggageAddon(BookingComponent bookingComponent) {
        super(bookingComponent);
    }

    @Override
    public double getPrice() {
        return super.getPrice() + EXTRA_LUGGAGE_PRICE;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Extra Luggage";
    }
}
