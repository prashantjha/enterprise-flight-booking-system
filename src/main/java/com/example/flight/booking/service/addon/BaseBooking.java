package com.example.flight.booking.service.addon;

public class BaseBooking extends BookingComponent {
    private double basePrice;
    private String description;

    public BaseBooking(double basePrice, String description) {
        this.basePrice = basePrice;
        this.description = description;
    }

    @Override
    public double getPrice() {
        return basePrice;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
