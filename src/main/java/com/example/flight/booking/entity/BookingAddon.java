package com.example.flight.booking.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "booking_addons")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingAddon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AddonType addonType;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Double price;

    public enum AddonType {
        EXTRA_LUGGAGE, MEAL, PRIORITY_BOARDING, INSURANCE, WIFI
    }
}
