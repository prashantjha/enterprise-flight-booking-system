-- Flight Booking System Sample Data
-- Indian airports, airlines, and flight routes
-- Date: 2025-08-15

USE `flight_booking`;

-- ============================================================================
-- Sample Airlines and Flights
-- ============================================================================

-- Insert Airlines/Flights
INSERT INTO `flights` (`flight_number`, `airline`, `total_capacity`) VALUES
-- Air India
('AI101', 'Air India', 180),
('AI102', 'Air India', 180),
('AI201', 'Air India', 320),
('AI202', 'Air India', 320),
('AI301', 'Air India', 150),
('AI302', 'Air India', 150),

-- IndiGo
('6E101', 'IndiGo', 186),
('6E102', 'IndiGo', 186),
('6E201', 'IndiGo', 186),
('6E202', 'IndiGo', 186),
('6E301', 'IndiGo', 186),
('6E302', 'IndiGo', 186),

-- Vistara
('UK101', 'Vistara', 158),
('UK102', 'Vistara', 158),
('UK201', 'Vistara', 236),
('UK202', 'Vistara', 236),

-- SpiceJet
('SG101', 'SpiceJet', 189),
('SG102', 'SpiceJet', 189),
('SG201', 'SpiceJet', 189),
('SG202', 'SpiceJet', 189),

-- Akasa Air
('QP101', 'Akasa Air', 186),
('QP102', 'Akasa Air', 186),

-- GoFirst
('G8101', 'GoFirst', 180),
('G8102', 'GoFirst', 180);

-- ============================================================================
-- Flight Schedules - Major Indian Routes
-- ============================================================================

-- Get the flight IDs for reference
SET @ai101_id = (SELECT id FROM flights WHERE flight_number = 'AI101');
SET @ai102_id = (SELECT id FROM flights WHERE flight_number = 'AI102');
SET @ai201_id = (SELECT id FROM flights WHERE flight_number = 'AI201');
SET @ai202_id = (SELECT id FROM flights WHERE flight_number = 'AI202');
SET @ai301_id = (SELECT id FROM flights WHERE flight_number = 'AI301');
SET @ai302_id = (SELECT id FROM flights WHERE flight_number = 'AI302');
SET @indigo101_id = (SELECT id FROM flights WHERE flight_number = '6E101');
SET @indigo102_id = (SELECT id FROM flights WHERE flight_number = '6E102');
SET @indigo201_id = (SELECT id FROM flights WHERE flight_number = '6E201');
SET @indigo202_id = (SELECT id FROM flights WHERE flight_number = '6E202');
SET @indigo301_id = (SELECT id FROM flights WHERE flight_number = '6E301');
SET @indigo302_id = (SELECT id FROM flights WHERE flight_number = '6E302');
SET @vistara101_id = (SELECT id FROM flights WHERE flight_number = 'UK101');
SET @vistara102_id = (SELECT id FROM flights WHERE flight_number = 'UK102');
SET @vistara201_id = (SELECT id FROM flights WHERE flight_number = 'UK201');
SET @vistara202_id = (SELECT id FROM flights WHERE flight_number = 'UK202');
SET @spice101_id = (SELECT id FROM flights WHERE flight_number = 'SG101');
SET @spice102_id = (SELECT id FROM flights WHERE flight_number = 'SG102');
SET @spice201_id = (SELECT id FROM flights WHERE flight_number = 'SG201');
SET @spice202_id = (SELECT id FROM flights WHERE flight_number = 'SG202');
SET @akasa101_id = (SELECT id FROM flights WHERE flight_number = 'QP101');
SET @akasa102_id = (SELECT id FROM flights WHERE flight_number = 'QP102');
SET @go101_id = (SELECT id FROM flights WHERE flight_number = 'G8101');
SET @go102_id = (SELECT id FROM flights WHERE flight_number = 'G8102');

-- Delhi to Mumbai (DEL-BOM)
INSERT INTO `schedules` (`flight_id`, `source`, `destination`, `departure_time`, `arrival_time`, `available_seats`, `base_fare`) VALUES
(@ai101_id, 'DEL', 'BOM', '2025-08-20 06:00:00', '2025-08-20 08:15:00', 165, 8500.00),
(@ai102_id, 'BOM', 'DEL', '2025-08-20 09:00:00', '2025-08-20 11:15:00', 170, 8500.00),
(@indigo101_id, 'DEL', 'BOM', '2025-08-20 14:00:00', '2025-08-20 16:15:00', 180, 7800.00),
(@indigo102_id, 'BOM', 'DEL', '2025-08-20 17:00:00', '2025-08-20 19:15:00', 175, 7800.00),

-- Delhi to Bangalore (DEL-BLR)
(@ai201_id, 'DEL', 'BLR', '2025-08-20 07:30:00', '2025-08-20 10:45:00', 280, 9200.00),
(@ai202_id, 'BLR', 'DEL', '2025-08-20 11:30:00', '2025-08-20 14:45:00', 290, 9200.00),
(@indigo201_id, 'DEL', 'BLR', '2025-08-20 15:30:00', '2025-08-20 18:45:00', 175, 8800.00),
(@indigo202_id, 'BLR', 'DEL', '2025-08-20 19:30:00', '2025-08-20 22:45:00', 170, 8800.00),

-- Mumbai to Bangalore (BOM-BLR)
(@ai301_id, 'BOM', 'BLR', '2025-08-20 08:00:00', '2025-08-20 09:30:00', 140, 6500.00),
(@ai302_id, 'BLR', 'BOM', '2025-08-20 10:30:00', '2025-08-20 12:00:00', 135, 6500.00),
(@indigo301_id, 'BOM', 'BLR', '2025-08-20 16:00:00', '2025-08-20 17:30:00', 175, 6200.00),
(@indigo302_id, 'BLR', 'BOM', '2025-08-20 18:30:00', '2025-08-20 20:00:00', 180, 6200.00),

-- Delhi to Kolkata (DEL-CCU)
(@vistara101_id, 'DEL', 'CCU', '2025-08-20 09:00:00', '2025-08-20 11:30:00', 145, 7800.00),
(@vistara102_id, 'CCU', 'DEL', '2025-08-20 12:30:00', '2025-08-20 15:00:00', 150, 7800.00),

-- Mumbai to Kolkata (BOM-CCU)
(@vistara201_id, 'BOM', 'CCU', '2025-08-20 10:00:00', '2025-08-20 12:30:00', 170, 8200.00),
(@vistara202_id, 'CCU', 'BOM', '2025-08-20 13:30:00', '2025-08-20 16:00:00', 165, 8200.00),

-- Delhi to Chennai (DEL-MAA)
(@spice101_id, 'DEL', 'MAA', '2025-08-20 11:00:00', '2025-08-20 14:00:00', 140, 9500.00),
(@spice102_id, 'MAA', 'DEL', '2025-08-20 15:00:00', '2025-08-20 18:00:00', 145, 9500.00),

-- Mumbai to Chennai (BOM-MAA)
(@spice201_id, 'BOM', 'MAA', '2025-08-20 12:00:00', '2025-08-20 13:45:00', 175, 7200.00),
(@spice202_id, 'MAA', 'BOM', '2025-08-20 14:45:00', '2025-08-20 16:30:00', 180, 7200.00),

-- Bangalore to Chennai (BLR-MAA)
(@akasa101_id, 'BLR', 'MAA', '2025-08-20 13:00:00', '2025-08-20 14:00:00', 170, 4500.00),
(@akasa102_id, 'MAA', 'BLR', '2025-08-20 15:00:00', '2025-08-20 16:00:00', 175, 4500.00),

-- Delhi to Hyderabad (DEL-HYD)
(@go101_id, 'DEL', 'HYD', '2025-08-20 14:00:00', '2025-08-20 16:45:00', 150, 8800.00),
(@go102_id, 'HYD', 'DEL', '2025-08-20 17:45:00', '2025-08-20 20:30:00', 155, 8800.00);

-- ============================================================================
-- Multi-hop Flights (Connecting Routes)
-- ============================================================================

-- Delhi to Kochi via Mumbai (DEL-BOM-COK) - Using existing flights
-- We'll use AI101 for DEL-BOM leg and create a new schedule for BOM-COK
INSERT INTO `schedules` (`flight_id`, `source`, `destination`, `departure_time`, `arrival_time`, `available_seats`, `base_fare`) VALUES
-- Second leg: BOM to COK using AI101 aircraft
(@ai101_id, 'BOM', 'COK', '2025-08-20 12:00:00', '2025-08-20 13:45:00', 80, 4000.00);

-- Get schedule IDs for hops
SET @del_bom_schedule = (SELECT id FROM schedules WHERE flight_id = @ai101_id AND source = 'DEL' AND destination = 'BOM');
SET @bom_cok_schedule = (SELECT id FROM schedules WHERE flight_id = @ai101_id AND source = 'BOM' AND destination = 'COK');

-- Insert hops for multi-hop flights
INSERT INTO `hops` (`flight_id`, `schedule_id`, `hop_order`, `source`, `destination`) VALUES
-- DEL-BOM-COK route
(@ai101_id, @del_bom_schedule, 1, 'DEL', 'BOM'),  -- First hop
(@ai101_id, @bom_cok_schedule, 2, 'BOM', 'COK');  -- Second hop

-- ============================================================================
-- Seat Configuration for Flights
-- ============================================================================

-- Generate seats for Air India AI101 (180 seats)
INSERT INTO `seats` (`flight_id`, `seat_number`, `seat_class`, `base_price`, `multiplier`, `is_available`) VALUES
-- First Class (Rows 1-2, 8 seats)
(@ai101_id, '1A', 'FIRST', 8500.00, 4.0, 1), (@ai101_id, '1B', 'FIRST', 8500.00, 4.0, 1),
(@ai101_id, '1C', 'FIRST', 8500.00, 4.0, 1), (@ai101_id, '1D', 'FIRST', 8500.00, 4.0, 1),
(@ai101_id, '2A', 'FIRST', 8500.00, 4.0, 1), (@ai101_id, '2B', 'FIRST', 8500.00, 4.0, 1),
(@ai101_id, '2C', 'FIRST', 8500.00, 4.0, 1), (@ai101_id, '2D', 'FIRST', 8500.00, 4.0, 1),

-- Business Class (Rows 3-8, 24 seats)
(@ai101_id, '3A', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '3B', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '3C', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '3D', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '4A', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '4B', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '4C', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '4D', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '5A', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '5B', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '5C', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '5D', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '6A', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '6B', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '6C', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '6D', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '7A', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '7B', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '7C', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '7D', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '8A', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '8B', 'BUSINESS', 8500.00, 2.5, 1),
(@ai101_id, '8C', 'BUSINESS', 8500.00, 2.5, 1), (@ai101_id, '8D', 'BUSINESS', 8500.00, 2.5, 1),

-- Premium Economy (Rows 9-14, 36 seats)
(@ai101_id, '9A', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '9B', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '9C', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '9D', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '9E', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '9F', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '10A', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '10B', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '10C', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '10D', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '10E', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '10F', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '11A', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '11B', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '11C', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '11D', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '11E', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '11F', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '12A', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '12B', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '12C', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '12D', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '12E', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '12F', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '13A', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '13B', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '13C', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '13D', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '13E', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '13F', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '14A', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '14B', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '14C', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '14D', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1),
(@ai101_id, '14E', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1), (@ai101_id, '14F', 'PREMIUM_ECONOMY', 8500.00, 1.5, 1);

-- Economy Class for AI101 (Sample rows 15-20)
INSERT INTO `seats` (`flight_id`, `seat_number`, `seat_class`, `base_price`, `multiplier`, `is_available`) VALUES
(@ai101_id, '15A', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '15B', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '15C', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '15D', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '15E', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '15F', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '16A', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '16B', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '16C', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '16D', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '16E', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '16F', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '17A', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '17B', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '17C', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '17D', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '17E', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '17F', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '18A', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '18B', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '18C', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '18D', 'ECONOMY', 8500.00, 1.0, 1),
(@ai101_id, '18E', 'ECONOMY', 8500.00, 1.0, 1), (@ai101_id, '18F', 'ECONOMY', 8500.00, 1.0, 1);

-- Sample seats for IndiGo 6E101 (Economy only)
INSERT INTO `seats` (`flight_id`, `seat_number`, `seat_class`, `base_price`, `multiplier`, `is_available`) VALUES
(@indigo101_id, '1A', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '1B', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '1C', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '1D', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '1E', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '1F', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '2A', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '2B', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '2C', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '2D', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '2E', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '2F', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '3A', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '3B', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '3C', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '3D', 'ECONOMY', 7800.00, 1.0, 1),
(@indigo101_id, '3E', 'ECONOMY', 7800.00, 1.0, 1), (@indigo101_id, '3F', 'ECONOMY', 7800.00, 1.0, 1);

-- ============================================================================
-- Sample Bookings for Testing
-- ============================================================================

INSERT INTO `bookings` (`pnr`, `booking_uuid`, `user_id`, `number_of_seats`, `total_price`, `status`, `created_at`, `confirmed_at`, `expires_at`) VALUES
('PNR1723501234567', '123e4567-e89b-12d3-a456-426614174000', 'user123', 2, 17000.00, 'CONFIRMED', '2025-08-15 10:00:00', '2025-08-15 10:05:00', NULL),
('PNR1723501234568', '987fcdeb-51a2-4567-8901-123456789abc', 'user456', 1, 15600.00, 'PENDING', '2025-08-15 11:00:00', NULL, '2025-08-15 11:10:00'),
('PNR1723501234569', 'def12345-6789-abcd-ef01-234567890123', 'user789', 3, 25500.00, 'CONFIRMED', '2025-08-15 12:00:00', '2025-08-15 12:08:00', NULL);

-- Sample booking seats
INSERT INTO `booking_seats` (`booking_id`, `seat_id`, `schedule_id`, `passenger_name`, `passenger_email`) VALUES
(1, 1, 1, 'Rajesh Kumar', 'rajesh.kumar@email.com'),
(1, 2, 1, 'Priya Sharma', 'priya.sharma@email.com'),
(2, 3, 1, 'Arjun Singh', 'arjun.singh@email.com'),
(3, 4, 3, 'Sneha Patel', 'sneha.patel@email.com'),
(3, 5, 3, 'Vikram Gupta', 'vikram.gupta@email.com'),
(3, 6, 3, 'Anita Reddy', 'anita.reddy@email.com');

-- Sample booking addons
INSERT INTO `booking_addons` (`booking_id`, `addon_type`, `description`, `price`) VALUES
(1, 'EXTRA_LUGGAGE', 'Additional 15kg baggage allowance', 50.00),
(1, 'MEAL', 'Vegetarian meal preference', 25.00),
(2, 'PRIORITY_BOARDING', 'Priority boarding access', 30.00),
(3, 'EXTRA_LUGGAGE', 'Additional 15kg baggage allowance', 50.00),
(3, 'MEAL', 'Non-vegetarian meal preference', 25.00),
(3, 'PRIORITY_BOARDING', 'Priority boarding access', 30.00);

-- ============================================================================
-- Create Views for Easy Querying
-- ============================================================================

-- View for flight search with schedules
CREATE OR REPLACE VIEW `flight_schedule_view` AS
SELECT
    f.id as flight_id,
    f.flight_number,
    f.airline,
    s.id as schedule_id,
    s.source,
    s.destination,
    s.departure_time,
    s.arrival_time,
    s.available_seats,
    s.base_fare,
    TIMESTAMPDIFF(MINUTE, s.departure_time, s.arrival_time) as duration_minutes
FROM flights f
JOIN schedules s ON f.id = s.flight_id
ORDER BY s.departure_time;

-- View for seat availability
CREATE OR REPLACE VIEW `seat_availability_view` AS
SELECT
    f.flight_number,
    f.airline,
    s.seat_class,
    COUNT(*) as total_seats,
    SUM(CASE WHEN s.is_available = 1 THEN 1 ELSE 0 END) as available_seats,
    SUM(CASE WHEN s.is_available = 0 THEN 1 ELSE 0 END) as booked_seats
FROM flights f
JOIN seats s ON f.id = s.flight_id
GROUP BY f.id, f.flight_number, f.airline, s.seat_class
ORDER BY f.flight_number, s.seat_class;

-- View for booking summary
CREATE OR REPLACE VIEW `booking_summary_view` AS
SELECT
    b.pnr,
    b.booking_uuid,
    b.user_id,
    b.status,
    b.total_price,
    b.created_at,
    b.confirmed_at,
    COUNT(bs.id) as seats_booked,
    GROUP_CONCAT(DISTINCT s.seat_number ORDER BY s.seat_number) as seat_numbers,
    f.flight_number,
    f.airline,
    sch.source,
    sch.destination,
    sch.departure_time
FROM bookings b
LEFT JOIN booking_seats bs ON b.id = bs.booking_id
LEFT JOIN seats s ON bs.seat_id = s.id
LEFT JOIN flights f ON s.flight_id = f.id
LEFT JOIN schedules sch ON bs.schedule_id = sch.id
GROUP BY b.id, b.pnr, b.booking_uuid, b.user_id, b.status, b.total_price,
         b.created_at, b.confirmed_at, f.flight_number, f.airline,
         sch.source, sch.destination, sch.departure_time
ORDER BY b.created_at DESC;
