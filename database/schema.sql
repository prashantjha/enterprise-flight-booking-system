-- Flight Booking System Database Schema
-- Created for Indian airports and flight routes
-- Date: 2025-08-15

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Create database
CREATE DATABASE IF NOT EXISTS `flight_booking` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `flight_booking`;

-- ============================================================================
-- Table: flights
-- ============================================================================
DROP TABLE IF EXISTS `flights`;
CREATE TABLE `flights` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `flight_number` varchar(10) NOT NULL,
  `airline` varchar(100) NOT NULL,
  `total_capacity` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_flight_number` (`flight_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: schedules
-- ============================================================================
DROP TABLE IF EXISTS `schedules`;
CREATE TABLE `schedules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `flight_id` bigint NOT NULL,
  `source` varchar(10) NOT NULL,
  `destination` varchar(10) NOT NULL,
  `departure_time` datetime NOT NULL,
  `arrival_time` datetime NOT NULL,
  `available_seats` int NOT NULL,
  `base_fare` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_schedule_flight` (`flight_id`),
  CONSTRAINT `FK_schedule_flight` FOREIGN KEY (`flight_id`) REFERENCES `flights` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: hops
-- ============================================================================
DROP TABLE IF EXISTS `hops`;
CREATE TABLE `hops` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `flight_id` bigint NOT NULL,
  `schedule_id` bigint NOT NULL,
  `hop_order` int NOT NULL,
  `source` varchar(10) NOT NULL,
  `destination` varchar(10) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_hop_flight` (`flight_id`),
  KEY `FK_hop_schedule` (`schedule_id`),
  CONSTRAINT `FK_hop_flight` FOREIGN KEY (`flight_id`) REFERENCES `flights` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_hop_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `schedules` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: seats
-- ============================================================================
DROP TABLE IF EXISTS `seats`;
CREATE TABLE `seats` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `flight_id` bigint NOT NULL,
  `seat_number` varchar(5) NOT NULL,
  `seat_class` varchar(20) NOT NULL,
  `base_price` decimal(10,2) NOT NULL,
  `multiplier` decimal(3,2) NOT NULL,
  `is_available` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  KEY `FK_seat_flight` (`flight_id`),
  UNIQUE KEY `UK_flight_seat` (`flight_id`, `seat_number`),
  CONSTRAINT `FK_seat_flight` FOREIGN KEY (`flight_id`) REFERENCES `flights` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: bookings
-- ============================================================================
DROP TABLE IF EXISTS `bookings`;
CREATE TABLE `bookings` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `pnr` varchar(20) NOT NULL,
  `booking_uuid` varchar(36) NOT NULL,
  `user_id` varchar(50) NOT NULL,
  `number_of_seats` int NOT NULL,
  `total_price` decimal(10,2) NOT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` datetime NOT NULL,
  `confirmed_at` datetime DEFAULT NULL,
  `expires_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_booking_pnr` (`pnr`),
  UNIQUE KEY `UK_booking_uuid` (`booking_uuid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: booking_hops
-- ============================================================================
DROP TABLE IF EXISTS `booking_hops`;
CREATE TABLE `booking_hops` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `booking_id` bigint NOT NULL,
  `hop_id` bigint NOT NULL,
  `hop_sequence` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_booking_hop_booking` (`booking_id`),
  KEY `FK_booking_hop_hop` (`hop_id`),
  CONSTRAINT `FK_booking_hop_booking` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_booking_hop_hop` FOREIGN KEY (`hop_id`) REFERENCES `hops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: booking_seats
-- ============================================================================
DROP TABLE IF EXISTS `booking_seats`;
CREATE TABLE `booking_seats` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `booking_id` bigint NOT NULL,
  `seat_id` bigint NOT NULL,
  `schedule_id` bigint NOT NULL,
  `passenger_name` varchar(100) NOT NULL,
  `passenger_email` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_booking_seat_booking` (`booking_id`),
  KEY `FK_booking_seat_seat` (`seat_id`),
  KEY `FK_booking_seat_schedule` (`schedule_id`),
  CONSTRAINT `FK_booking_seat_booking` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_booking_seat_seat` FOREIGN KEY (`seat_id`) REFERENCES `seats` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_booking_seat_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `schedules` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Table: booking_addons
-- ============================================================================
DROP TABLE IF EXISTS `booking_addons`;
CREATE TABLE `booking_addons` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `booking_id` bigint NOT NULL,
  `addon_type` varchar(30) NOT NULL,
  `description` varchar(200) NOT NULL,
  `price` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK_booking_addon_booking` (`booking_id`),
  CONSTRAINT `FK_booking_addon_booking` FOREIGN KEY (`booking_id`) REFERENCES `bookings` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
