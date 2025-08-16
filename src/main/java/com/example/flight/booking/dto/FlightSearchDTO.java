package com.example.flight.booking.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class FlightSearchDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlightSearchRequest {
        private String source;
        private String destination;
        private LocalDateTime departureTime;
        private Integer numberOfSeats;
        private Boolean sortByPrice;
        private Integer maxHops;
        private String seatClass;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FlightSearchResult {
        private UUID uuid;
        private String flightNumber;
        private String airline;
        private LocalDateTime departureTime;
        private LocalDateTime arrivalTime;
        private Double price;
        private Integer numberOfHops;
        private List<ScheduleInfo> schedules;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ScheduleInfo {
            private Long scheduleId;
            private String source;
            private String destination;
            private LocalDateTime departureTime;
            private LocalDateTime arrivalTime;
            private Integer availableSeats;
        }
    }
}
