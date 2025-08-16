package com.example.flight.booking.service.addon;

/**
 * Priority boarding addon decorator that adds early boarding privileges to bookings.
 *
 * This decorator provides priority boarding access, allowing passengers to
 * board the aircraft ahead of regular passengers. This service includes
 * dedicated check-in counters and expedited security processing.
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
public class PriorityBoardingAddon extends AddonDecorator {
    private static final double PRIORITY_BOARDING_PRICE = 30.0;

    public PriorityBoardingAddon(BookingComponent bookingComponent) {
        super(bookingComponent);
    }

    @Override
    public double getPrice() {
        return super.getPrice() + PRIORITY_BOARDING_PRICE;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Priority Boarding";
    }
}
