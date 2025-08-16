package com.example.flight.booking.service.addon;

/**
 * Meal addon decorator that adds dining services to bookings.
 *
 * This decorator provides in-flight meal options for passengers,
 * including vegetarian, non-vegetarian, and special dietary requirements.
 * The addon includes meal pricing and service description updates.
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
public class MealAddon extends AddonDecorator {
    private static final double MEAL_PRICE = 25.0;

    public MealAddon(BookingComponent bookingComponent) {
        super(bookingComponent);
    }

    @Override
    public double getPrice() {
        return super.getPrice() + MEAL_PRICE;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + ", Meal";
    }
}
