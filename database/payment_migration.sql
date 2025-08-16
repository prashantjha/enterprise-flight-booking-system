-- Payment System Database Migration
-- Add payment tables to support multiple gateway integration

-- Create payments table
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(255) UNIQUE NOT NULL,
    gateway_transaction_id VARCHAR(255),
    order_id VARCHAR(255) NOT NULL,
    booking_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'INR',
    payment_method ENUM('CREDIT_CARD', 'DEBIT_CARD', 'NET_BANKING', 'UPI', 'WALLET', 'EMI') NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'SUCCESS', 'FAILED', 'CANCELLED', 'REFUNDED', 'PARTIAL_REFUND') NOT NULL,
    gateway_name VARCHAR(50) NOT NULL,
    customer_email VARCHAR(255),
    customer_phone VARCHAR(20),
    failure_reason TEXT,
    gateway_response JSON,
    payment_url TEXT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_booking_id (booking_id),
    INDEX idx_status (status),
    INDEX idx_gateway_name (gateway_name),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
);

-- Update bookings table to include new payment statuses
ALTER TABLE bookings
MODIFY COLUMN status ENUM('PENDING', 'CONFIRMED', 'CANCELLED', 'EXPIRED', 'PAYMENT_PENDING', 'PAYMENT_FAILED') NOT NULL;
