package com.example.flight.booking.service.payment;

import com.example.flight.booking.dto.PaymentDTO;

/**
 * Strategy interface for different payment gateway providers.
 *
 * This interface defines the contract that all payment gateway implementations
 * must follow, enabling the system to support multiple payment providers
 * using the Strategy design pattern.
 *
 * Supported operations:
 * - Payment processing with validation
 * - Payment status verification
 * - Refund processing for cancellations
 * - Transaction history retrieval
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
public interface PaymentStrategy {

    /**
     * Processes a payment transaction through the specific gateway.
     *
     * @param paymentRequest The payment request containing amount, payment method, and details
     * @return PaymentResponse with transaction status, gateway reference, and details
     * @throws PaymentException if payment processing fails
     */
    PaymentDTO.PaymentResponse processPayment(PaymentDTO.PaymentRequest paymentRequest);

    /**
     * Verifies the status of an existing payment transaction.
     *
     * @param transactionId The gateway-specific transaction identifier
     * @return PaymentResponse with current transaction status
     */
    PaymentDTO.PaymentResponse verifyPayment(String transactionId);

    /**
     * Processes a refund for a previously successful payment.
     *
     * @param refundRequest The refund request containing original transaction details
     * @return PaymentResponse with refund status and reference
     * @throws PaymentException if refund processing fails
     */
    PaymentDTO.PaymentResponse processRefund(PaymentDTO.RefundRequest refundRequest);

    /**
     * Returns the name/identifier of this payment gateway.
     *
     * @return String identifier for the payment gateway (e.g., "RAZORPAY", "PAYU")
     */
    String getGatewayName();

    /**
     * Checks if this gateway supports the specified payment method.
     *
     * @param paymentMethod The payment method to check
     * @return true if supported, false otherwise
     */
    boolean supportsPaymentMethod(PaymentDTO.PaymentMethod paymentMethod);
}
