package com.example.flight.booking.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

public class BookingDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookingRequest {
        private UUID flightSearchUuid;
        private String userId;
        private List<Long> selectedSeatIds; // Optional
        private List<AddonRequest> addons; // Optional
        private PaymentMethod paymentMethod;
        private PaymentAttributes paymentAttributes;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class AddonRequest {
            private String addonType;
            private String description;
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
