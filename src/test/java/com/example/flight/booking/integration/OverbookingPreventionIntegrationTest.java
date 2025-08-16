package com.example.flight.booking.integration;

import com.example.flight.booking.config.TestConfig;
import com.example.flight.booking.dto.BookingDTO;
import com.example.flight.booking.entity.Booking;
import com.example.flight.booking.entity.Flight;
import com.example.flight.booking.entity.Schedule;
import com.example.flight.booking.entity.Seat;
import com.example.flight.booking.repository.BookingRepository;
import com.example.flight.booking.repository.FlightRepository;
import com.example.flight.booking.repository.ScheduleRepository;
import com.example.flight.booking.repository.SeatRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the complete booking system focusing on
 * distributed locking and overbooking prevention in real scenarios.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.sql.init.mode=always",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MySQL"
})
@Sql(scripts = "/schema.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Transactional
@Import(TestConfig.class)
class OverbookingPreventionIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private SeatRepository seatRepository;

    private ObjectMapper objectMapper;
    private Flight testFlight;
    private Schedule testSchedule;
    private List<Seat> testSeats;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Clean up any existing data
        bookingRepository.deleteAll();
        seatRepository.deleteAll();
        scheduleRepository.deleteAll();
        flightRepository.deleteAll();

        // Create test flight
        testFlight = new Flight();
        testFlight.setFlightNumber("AI101");
        testFlight.setAirline("Air India");
        testFlight.setTotalCapacity(180);
        testFlight = flightRepository.save(testFlight);

        // Use fixed departure time to avoid timing issues
        LocalDateTime fixedDepartureTime = LocalDateTime.of(2025, 8, 17, 10, 0);
        LocalDateTime fixedArrivalTime = LocalDateTime.of(2025, 8, 17, 12, 0);

        // Create test schedule with limited seats
        testSchedule = new Schedule();
        testSchedule.setFlight(testFlight);
        testSchedule.setSource("DEL");
        testSchedule.setDestination("BLR");
        testSchedule.setDepartureTime(fixedDepartureTime);
        testSchedule.setArrivalTime(fixedArrivalTime);
        testSchedule.setBaseFare(5000.0);
        testSchedule.setAvailableSeats(2); // Only 2 seats available for testing
        testSchedule = scheduleRepository.save(testSchedule);

        // Create test seats
        for (int i = 1; i <= 2; i++) {
            Seat seat = new Seat();
            seat.setFlight(testFlight);
            seat.setSeatNumber(i + "A");
            seat.setSeatClass(Seat.SeatClass.ECONOMY);
            seat.setBasePrice(1000.0);
            seat.setMultiplier(1.0);
            seat.setIsAvailable(true);
            seatRepository.save(seat);
        }

        testSeats = seatRepository.findAll();
    }


    @Test
    @Transactional
    void testMultiSeatBooking_ExceedsCapacity_PreventOverbooking() throws Exception {
        // Given - User trying to book 3 seats when only 2 are available
        BookingDTO.BookingRequest request = createBookingRequest("user1");
        request.setNumberOfSeats(3); // More seats than available

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<BookingDTO.BookingRequest> entity = new HttpEntity<>(request, headers);

        // When
        ResponseEntity<BookingDTO.BookingResponse> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/v1/bookings",
                entity,
                BookingDTO.BookingResponse.class);

        // Then
        assertTrue(response.getStatusCode().is4xxClientError(),
                "Booking should fail when requesting more seats than available");

        // Verify no booking was created
        List<Booking> bookings = bookingRepository.findAll();
        assertTrue(bookings.isEmpty(), "No bookings should be created");
    }


    private BookingDTO.BookingRequest createBookingRequest(String userId) {
        BookingDTO.BookingRequest request = new BookingDTO.BookingRequest();
        request.setFlightNumber(testFlight.getFlightNumber());
        request.setAirline(testFlight.getAirline());
        request.setSource(testSchedule.getSource());
        request.setDestination(testSchedule.getDestination());
        request.setDepartureTime(testSchedule.getDepartureTime());
        request.setArrivalTime(testSchedule.getArrivalTime());
        request.setSeatClass("ECONOMY");
        request.setBasePrice(testSchedule.getBaseFare());
        request.setNumberOfSeats(1);
        request.setUserId(userId);

        // Add passenger info
        BookingDTO.BookingRequest.PassengerInfo passenger = new BookingDTO.BookingRequest.PassengerInfo();
        passenger.setFirstName("Test");
        passenger.setLastName("User" + userId.substring(4));
        passenger.setEmail(userId + "@test.com");
        passenger.setPhone("+91-98765432" + userId.substring(4) + "0");
        passenger.setDateOfBirth("1990-01-15");
        passenger.setGender("MALE");
        request.setPassengers(Collections.singletonList(passenger));

        // Add payment info
        BookingDTO.BookingRequest.PaymentAttributes paymentAttrs =
                new BookingDTO.BookingRequest.PaymentAttributes();
        paymentAttrs.setCardNumber("1234-5678-9012-345" + userId.substring(4));
        paymentAttrs.setExpiryMonth("12");
        paymentAttrs.setExpiryYear("2025");
        paymentAttrs.setCvv("123");
        paymentAttrs.setCardHolderName("Test User" + userId.substring(4));

        request.setPaymentMethod(BookingDTO.BookingRequest.PaymentMethod.CREDIT_CARD);
        request.setPaymentAttributes(paymentAttrs);

        return request;
    }
}
