package com.example.flight.booking.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class BookingDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingRequest {
        // Flight Information (replacing flightSearchUuid)
        private String flightNumber;
        private String airline;
        private String source;
        private String destination;
        private LocalDateTime departureTime;
        private LocalDateTime arrivalTime;
        private String seatClass;
        private Double basePrice;
        private Integer numberOfSeats;
        private List<FlightLeg> flightLegs; // For multi-hop flights

        // Passenger Information
        private String userId;
        private List<PassengerInfo> passengers;

        // Seat Selection
        private List<Long> selectedSeatIds; // Optional

        // Add-ons
        private List<AddonRequest> addons; // Optional

        // Payment Information
        private PaymentMethod paymentMethod;
        private PaymentAttributes paymentAttributes;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class FlightLeg {
            private String flightNumber;
            private String airline;
            private String source;
            private String destination;
            private LocalDateTime departureTime;
            private LocalDateTime arrivalTime;
            private Integer availableSeats;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PassengerInfo {
            private String firstName;
            private String lastName;
            private String email;
            private String phone;
            private String dateOfBirth; // YYYY-MM-DD format
            private String gender;
            private String passportNumber; // Optional for international flights
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AddonRequest {
            private String addonType;
            private String description;
            private Double price;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PaymentAttributes {
            private String cardNumber;
            private String expiryMonth;
            private String expiryYear;
            private String cvv;
            private String cardHolderName;
        }

        public enum PaymentMethod {
            CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI, WALLET
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingResponse {
        private String pnr;
        private UUID bookingUuid;
        private String status;
        private Double totalPrice;
        private List<ScheduleInfo> schedules;
        private List<SeatInfo> seats;
        private List<AddonInfo> addons;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ScheduleInfo {
            private String source;
            private String destination;
            private String departureTime;
            private String arrivalTime;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class SeatInfo {
            private String seatNumber;
            private String seatClass;
            private String passengerName;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AddonInfo {
            private String type;
            private String description;
            private Double price;
        }
    }
}
