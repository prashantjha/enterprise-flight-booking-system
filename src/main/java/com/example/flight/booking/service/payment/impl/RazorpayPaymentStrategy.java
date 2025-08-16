package com.example.flight.booking.service.payment.impl;

import com.example.flight.booking.dto.PaymentDTO;
import com.example.flight.booking.service.payment.PaymentException;
import com.example.flight.booking.service.payment.PaymentStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Razorpay payment gateway implementation.
 *
 * Integrates with Razorpay APIs for payment processing, verification,
 * and refunds. Supports all major payment methods including cards,
 * UPI, net banking, and wallets.
 *
 * @author Flight Booking System
 * @version 1.0
 */
@Component("razorpayStrategy")
@Slf4j
public class RazorpayPaymentStrategy implements PaymentStrategy {

    @Value("${payment.razorpay.key.id:rzp_test_key}")
    private String razorpayKeyId;

    @Value("${payment.razorpay.key.secret:rzp_test_secret}")
    private String razorpayKeySecret;

    @Value("${payment.razorpay.webhook.secret:webhook_secret}")
    private String webhookSecret;

    @Override
    public PaymentDTO.PaymentResponse processPayment(PaymentDTO.PaymentRequest paymentRequest) {
        log.info("Processing Razorpay payment for order: {}", paymentRequest.getOrderId());

        try {
            // Simulate Razorpay API call
            validatePaymentRequest(paymentRequest);

            // Create Razorpay order
            String razorpayOrderId = createRazorpayOrder(paymentRequest);

            // Build response
            PaymentDTO.PaymentResponse response = new PaymentDTO.PaymentResponse();
            response.setTransactionId(UUID.randomUUID().toString());
            response.setGatewayTransactionId(razorpayOrderId);
            response.setOrderId(paymentRequest.getOrderId());
            response.setAmount(paymentRequest.getAmount());
            response.setCurrency(paymentRequest.getCurrency());
            response.setGatewayName("RAZORPAY");
            response.setTransactionTime(LocalDateTime.now());

            // For card payments, return success directly (in real scenario, this would be async)
            if (paymentRequest.getPaymentMethod() == PaymentDTO.PaymentMethod.CREDIT_CARD ||
                paymentRequest.getPaymentMethod() == PaymentDTO.PaymentMethod.DEBIT_CARD) {
                response.setStatus(PaymentDTO.PaymentStatus.SUCCESS);
            } else {
                // For UPI/Net Banking, return pending status with payment URL
                response.setStatus(PaymentDTO.PaymentStatus.PENDING);
                response.setPaymentUrl("https://checkout.razorpay.com/" + razorpayOrderId);
            }

            // Add gateway-specific metadata
            Map<String, String> gatewayResponse = new HashMap<>();
            gatewayResponse.put("razorpay_order_id", razorpayOrderId);
            gatewayResponse.put("key_id", razorpayKeyId);
            response.setGatewayResponse(gatewayResponse);

            log.info("Razorpay payment processed successfully: {}", response.getTransactionId());
            return response;

        } catch (Exception e) {
            log.error("Razorpay payment processing failed: {}", e.getMessage(), e);
            throw new PaymentException("Payment processing failed: " + e.getMessage(),
                                     "RAZORPAY_PROCESS_ERROR", "RAZORPAY", e);
        }
    }

    @Override
    public PaymentDTO.PaymentResponse verifyPayment(String transactionId) {
        log.info("Verifying Razorpay payment: {}", transactionId);

        try {
            // Simulate Razorpay payment verification API call
            PaymentDTO.PaymentResponse response = new PaymentDTO.PaymentResponse();
            response.setTransactionId(transactionId);
            response.setGatewayTransactionId("rzp_" + transactionId);
            response.setStatus(PaymentDTO.PaymentStatus.SUCCESS);
            response.setGatewayName("RAZORPAY");
            response.setTransactionTime(LocalDateTime.now());

            return response;

        } catch (Exception e) {
            log.error("Razorpay payment verification failed: {}", e.getMessage(), e);
            throw new PaymentException("Payment verification failed: " + e.getMessage(),
                                     "RAZORPAY_VERIFY_ERROR", "RAZORPAY", e);
        }
    }

    @Override
    public PaymentDTO.PaymentResponse processRefund(PaymentDTO.RefundRequest refundRequest) {
        log.info("Processing Razorpay refund for transaction: {}", refundRequest.getOriginalTransactionId());

        try {
            // Simulate Razorpay refund API call
            PaymentDTO.PaymentResponse response = new PaymentDTO.PaymentResponse();
            response.setTransactionId(UUID.randomUUID().toString());
            response.setGatewayTransactionId("rfnd_" + UUID.randomUUID().toString().substring(0, 14));
            response.setOrderId(refundRequest.getOrderId());
            response.setAmount(refundRequest.getRefundAmount());
            response.setStatus(PaymentDTO.PaymentStatus.REFUNDED);
            response.setGatewayName("RAZORPAY");
            response.setTransactionTime(LocalDateTime.now());

            log.info("Razorpay refund processed successfully: {}", response.getTransactionId());
            return response;

        } catch (Exception e) {
            log.error("Razorpay refund processing failed: {}", e.getMessage(), e);
            throw new PaymentException("Refund processing failed: " + e.getMessage(),
                                     "RAZORPAY_REFUND_ERROR", "RAZORPAY", e);
        }
    }

    @Override
    public String getGatewayName() {
        return "RAZORPAY";
    }

    @Override
    public boolean supportsPaymentMethod(PaymentDTO.PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI, WALLET, EMI -> true;
        };
    }

    private void validatePaymentRequest(PaymentDTO.PaymentRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new PaymentException("Invalid payment amount", "INVALID_AMOUNT", "RAZORPAY");
        }

        if (request.getCustomerInfo() == null || request.getCustomerInfo().getEmail() == null) {
            throw new PaymentException("Customer email is required", "MISSING_CUSTOMER_INFO", "RAZORPAY");
        }

        if (!supportsPaymentMethod(request.getPaymentMethod())) {
            throw new PaymentException("Payment method not supported", "UNSUPPORTED_METHOD", "RAZORPAY");
        }
    }

    private String createRazorpayOrder(PaymentDTO.PaymentRequest request) {
        // In real implementation, this would call Razorpay Order API
        return "order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
    }
}
