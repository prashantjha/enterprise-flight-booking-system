package com.example.flight.booking.service.addon;

public abstract class AddonDecorator extends BookingComponent {
    protected BookingComponent bookingComponent;

    public AddonDecorator(BookingComponent bookingComponent) {
        this.bookingComponent = bookingComponent;
    }

    @Override
    public double getPrice() {
        return bookingComponent.getPrice();
    }

    @Override
    public String getDescription() {
        return bookingComponent.getDescription();
    }
}
