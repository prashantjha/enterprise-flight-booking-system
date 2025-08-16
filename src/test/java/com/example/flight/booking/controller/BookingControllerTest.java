package com.example.flight.booking.controller;

import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.service.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for BookingController focusing on REST API endpoints
 * and overbooking prevention scenarios.
 */
@ExtendWith(MockitoExtension.class)
@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    private ObjectMapper objectMapper;
    private BookingDTO.BookingRequest validBookingRequest;
    private BookingDTO.BookingResponse mockBookingResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Setup valid booking request
        validBookingRequest = new BookingDTO.BookingRequest();
        validBookingRequest.setFlightNumber("AI101");
        validBookingRequest.setAirline("Air India");
        validBookingRequest.setSource("DEL");
        validBookingRequest.setDestination("BLR");
        validBookingRequest.setDepartureTime(LocalDateTime.now().plusDays(1));
        validBookingRequest.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        validBookingRequest.setSeatClass("ECONOMY");
        validBookingRequest.setBasePrice(5000.0);
        validBookingRequest.setNumberOfSeats(1);
        validBookingRequest.setUserId("user123");

        // Setup passenger info
        BookingDTO.BookingRequest.PassengerInfo passenger = new BookingDTO.BookingRequest.PassengerInfo();
        passenger.setFirstName("John");
        passenger.setLastName("Doe");
        passenger.setEmail("john.doe@email.com");
        passenger.setPhone("+91-9876543210");
        passenger.setDateOfBirth("1990-01-15");
        passenger.setGender("MALE");
        passenger.setPassportNumber("A12345678");
        validBookingRequest.setPassengers(Collections.singletonList(passenger));

        // Setup payment info
        BookingDTO.BookingRequest.PaymentAttributes paymentAttrs =
            new BookingDTO.BookingRequest.PaymentAttributes();
        paymentAttrs.setCardNumber("1234-5678-9012-3456");
        paymentAttrs.setExpiryMonth("12");
        paymentAttrs.setExpiryYear("2025");
        paymentAttrs.setCvv("123");
        paymentAttrs.setCardHolderName("John Doe");

        validBookingRequest.setPaymentMethod(BookingDTO.BookingRequest.PaymentMethod.CREDIT_CARD);
        validBookingRequest.setPaymentAttributes(paymentAttrs);

        // Setup mock response
        mockBookingResponse = new BookingDTO.BookingResponse();
        mockBookingResponse.setPnr("PNR123456789");
        mockBookingResponse.setBookingUuid(UUID.randomUUID());
        mockBookingResponse.setStatus("PENDING");
        mockBookingResponse.setTotalPrice(5500.0);

        BookingDTO.BookingResponse.SeatInfo seatInfo = new BookingDTO.BookingResponse.SeatInfo();
        seatInfo.setSeatNumber("12A");
        seatInfo.setSeatClass("ECONOMY");
        seatInfo.setPassengerName("John Doe");
        mockBookingResponse.setSeats(Collections.singletonList(seatInfo));

        BookingDTO.BookingResponse.ScheduleInfo scheduleInfo = new BookingDTO.BookingResponse.ScheduleInfo();
        scheduleInfo.setSource("DEL");
        scheduleInfo.setDestination("BLR");
        scheduleInfo.setDepartureTime(LocalDateTime.now().plusDays(1).toString());
        scheduleInfo.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2).toString());
        mockBookingResponse.setSchedules(Collections.singletonList(scheduleInfo));
    }

    @Test
    void testCreateBooking_Success() throws Exception {
        // Given
        when(bookingService.createBooking(any(BookingDTO.BookingRequest.class)))
            .thenReturn(mockBookingResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookingRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnr").value("PNR123456789"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalPrice").value(5500.0))
                .andExpect(jsonPath("$.seats[0].seatNumber").value("12A"))
                .andExpect(jsonPath("$.seats[0].passengerName").value("John Doe"))
                .andExpect(jsonPath("$.schedules[0].source").value("DEL"))
                .andExpect(jsonPath("$.schedules[0].destination").value("BLR"));
    }

    @Test
    void testCreateBooking_OverbookingScenario_Returns400() throws Exception {
        // Given - Simulate overbooking scenario
        when(bookingService.createBooking(any(BookingDTO.BookingRequest.class)))
            .thenThrow(new RuntimeException("Unable to lock seats - flight may be fully booked"));

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookingRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBooking_InvalidFlightDetails_Returns400() throws Exception {
        // Given - Simulate flight not found scenario
        when(bookingService.createBooking(any(BookingDTO.BookingRequest.class)))
            .thenThrow(new RuntimeException("Flight schedule not found for AI999"));

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookingRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBooking_MissingRequiredFields_Returns400() throws Exception {
        // Given - Request with missing required fields
        BookingDTO.BookingRequest invalidRequest = new BookingDTO.BookingRequest();
        invalidRequest.setFlightNumber("AI101");
        // Missing other required fields

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBooking_WithMultiHopFlight_Success() throws Exception {
        // Given - Multi-hop flight request
        BookingDTO.BookingRequest.FlightLeg leg1 = new BookingDTO.BookingRequest.FlightLeg();
        leg1.setFlightNumber("AI101");
        leg1.setAirline("Air India");
        leg1.setSource("DEL");
        leg1.setDestination("BOM");
        leg1.setDepartureTime(LocalDateTime.now().plusDays(1));
        leg1.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(2));
        leg1.setAvailableSeats(150);

        BookingDTO.BookingRequest.FlightLeg leg2 = new BookingDTO.BookingRequest.FlightLeg();
        leg2.setFlightNumber("AI102");
        leg2.setAirline("Air India");
        leg2.setSource("BOM");
        leg2.setDestination("BLR");
        leg2.setDepartureTime(LocalDateTime.now().plusDays(1).plusHours(3));
        leg2.setArrivalTime(LocalDateTime.now().plusDays(1).plusHours(5));
        leg2.setAvailableSeats(150);

        validBookingRequest.setFlightLegs(java.util.Arrays.asList(leg1, leg2));

        when(bookingService.createBooking(any(BookingDTO.BookingRequest.class)))
            .thenReturn(mockBookingResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookingRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnr").value("PNR123456789"));
    }

    @Test
    void testCreateBooking_WithAddons_Success() throws Exception {
        // Given - Request with addons
        BookingDTO.BookingRequest.AddonRequest addon = new BookingDTO.BookingRequest.AddonRequest();
        addon.setAddonType("EXTRA_LUGGAGE");
        addon.setDescription("Additional 20kg baggage");
        addon.setPrice(1500.0);

        validBookingRequest.setAddons(Collections.singletonList(addon));

        BookingDTO.BookingResponse.AddonInfo addonInfo = new BookingDTO.BookingResponse.AddonInfo();
        addonInfo.setType("EXTRA_LUGGAGE");
        addonInfo.setDescription("Additional 20kg baggage");
        addonInfo.setPrice(1500.0);
        mockBookingResponse.setAddons(Collections.singletonList(addonInfo));
        mockBookingResponse.setTotalPrice(7000.0); // Base price + addon

        when(bookingService.createBooking(any(BookingDTO.BookingRequest.class)))
            .thenReturn(mockBookingResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validBookingRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(7000.0))
                .andExpect(jsonPath("$.addons[0].type").value("EXTRA_LUGGAGE"))
                .andExpect(jsonPath("$.addons[0].price").value(1500.0));
    }

    @Test
    void testGetBooking_Success() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.getBookingByUuid(eq(bookingUuid)))
            .thenReturn(mockBookingResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/bookings/{bookingUuid}", bookingUuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pnr").value("PNR123456789"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void testGetBooking_NotFound_Returns404() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.getBookingByUuid(eq(bookingUuid)))
            .thenThrow(new RuntimeException("Booking not found"));

        // When & Then
        mockMvc.perform(get("/api/v1/bookings/{bookingUuid}", bookingUuid))
                .andExpect(status().isNotFound());
    }

    @Test
    void testConfirmBooking_Success() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.confirmBooking(eq(bookingUuid))).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/v1/bookings/{bookingUuid}/confirm", bookingUuid))
                .andExpect(status().isOk())
                .andExpect(content().string("Booking confirmed successfully"));
    }

    @Test
    void testConfirmBooking_Failed_Returns400() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.confirmBooking(eq(bookingUuid))).thenReturn(false);

        // When & Then
        mockMvc.perform(post("/api/v1/bookings/{bookingUuid}/confirm", bookingUuid))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Booking confirmation failed"));
    }

    @Test
    void testConfirmBooking_ExpiredBooking_Returns400() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.confirmBooking(eq(bookingUuid)))
            .thenThrow(new RuntimeException("Booking has expired"));

        // When & Then
        mockMvc.perform(post("/api/v1/bookings/{bookingUuid}/confirm", bookingUuid))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Booking has expired"));
    }

    @Test
    void testCancelBooking_Success() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.cancelBooking(eq(bookingUuid))).thenReturn(true);

        // When & Then
        mockMvc.perform(post("/api/v1/bookings/{bookingUuid}/cancel", bookingUuid))
                .andExpect(status().isOk())
                .andExpect(content().string("Booking cancelled successfully"));
    }

    @Test
    void testCancelBooking_AlreadyCancelled_Returns400() throws Exception {
        // Given
        UUID bookingUuid = UUID.randomUUID();
        when(bookingService.cancelBooking(eq(bookingUuid)))
            .thenThrow(new RuntimeException("Booking is already cancelled"));

        // When & Then
        mockMvc.perform(post("/api/v1/bookings/{bookingUuid}/cancel", bookingUuid))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Booking is already cancelled"));
    }

    @Test
    void testCreateBooking_InvalidJson_Returns400() throws Exception {
        // Given - Invalid JSON payload
        String invalidJson = "{ invalid json }";

        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCreateBooking_EmptyPayload_Returns400() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
