package com.example.flight.booking.service;

import com.example.flight.booking.dto.PaymentDTO;
import com.example.flight.booking.service.payment.PaymentException;
import com.example.flight.booking.service.payment.PaymentStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Main payment service that orchestrates different payment gateways.
 *
 * This service acts as the Strategy Context in the Strategy pattern,
 * dynamically selecting the appropriate payment gateway based on
 * configuration, payment method, and availability.
 *
 * Features:
 * - Dynamic gateway selection based on payment method and preferences
 * - Fallback mechanism for gateway failures
 * - Load balancing across multiple gateways
 * - Centralized payment processing, verification, and refund operations
 *
 * @author Flight Booking System
 * @version 1.0
 */
@Service
@Slf4j
public class PaymentService {

    private final Map<String, PaymentStrategy> paymentStrategies;

    @Value("${payment.default.gateway:RAZORPAY}")
    private String defaultGateway;

    @Value("${payment.fallback.gateway:PAYU}")
    private String fallbackGateway;

    @Autowired
    public PaymentService(List<PaymentStrategy> paymentStrategiesList) {
        this.paymentStrategies = paymentStrategiesList.stream()
                .collect(Collectors.toMap(
                    PaymentStrategy::getGatewayName,
                    Function.identity()
                ));
        log.info("Initialized PaymentService with gateways: {}", paymentStrategies.keySet());
    }

    /**
     * Processes payment using the optimal gateway for the given request.
     *
     * @param paymentRequest The payment request details
     * @return PaymentResponse with transaction details and status
     * @throws PaymentException if all configured gateways fail
     */
    public PaymentDTO.PaymentResponse processPayment(PaymentDTO.PaymentRequest paymentRequest) {
        return processPayment(paymentRequest, null);
    }

    /**
     * Processes payment using a specific gateway.
     *
     * @param paymentRequest The payment request details
     * @param preferredGateway The preferred payment gateway (optional)
     * @return PaymentResponse with transaction details and status
     */
    public PaymentDTO.PaymentResponse processPayment(PaymentDTO.PaymentRequest paymentRequest,
                                                    String preferredGateway) {
        log.info("Processing payment for order: {} with preferred gateway: {}",
                paymentRequest.getOrderId(), preferredGateway);

        PaymentStrategy strategy = selectPaymentStrategy(paymentRequest.getPaymentMethod(), preferredGateway);

        try {
            PaymentDTO.PaymentResponse response = strategy.processPayment(paymentRequest);
            log.info("Payment processed successfully via {}: {}",
                    strategy.getGatewayName(), response.getTransactionId());
            return response;

        } catch (PaymentException e) {
            log.warn("Payment failed via {}, trying fallback gateway", strategy.getGatewayName());

            // Try fallback gateway if primary fails
            if (!strategy.getGatewayName().equals(fallbackGateway)) {
                try {
                    PaymentStrategy fallbackStrategy = paymentStrategies.get(fallbackGateway);
                    if (fallbackStrategy != null && fallbackStrategy.supportsPaymentMethod(paymentRequest.getPaymentMethod())) {
                        log.info("Retrying payment with fallback gateway: {}", fallbackGateway);
                        return fallbackStrategy.processPayment(paymentRequest);
                    }
                } catch (Exception fallbackException) {
                    log.error("Fallback payment also failed: {}", fallbackException.getMessage());
                }
            }

            throw e; // Rethrow original exception if fallback also fails
        }
    }

    /**
     * Verifies payment status across all gateways.
     *
     * @param transactionId The transaction ID to verify
     * @param gatewayName The specific gateway to check (optional)
     * @return PaymentResponse with current transaction status
     */
    public PaymentDTO.PaymentResponse verifyPayment(String transactionId, String gatewayName) {
        log.info("Verifying payment: {} via gateway: {}", transactionId, gatewayName);

        if (gatewayName != null && paymentStrategies.containsKey(gatewayName)) {
            return paymentStrategies.get(gatewayName).verifyPayment(transactionId);
        }

        // If gateway not specified, try all gateways
        for (PaymentStrategy strategy : paymentStrategies.values()) {
            try {
                PaymentDTO.PaymentResponse response = strategy.verifyPayment(transactionId);
                if (response.getStatus() != PaymentDTO.PaymentStatus.FAILED) {
                    return response;
                }
            } catch (Exception e) {
                log.debug("Payment verification failed via {}: {}", strategy.getGatewayName(), e.getMessage());
            }
        }

        throw new PaymentException("Payment verification failed across all gateways",
                                 "VERIFICATION_FAILED", "ALL");
    }

    /**
     * Processes refund through the original payment gateway.
     *
     * @param refundRequest The refund request details
     * @param originalGateway The gateway used for original payment
     * @return PaymentResponse with refund status
     */
    public PaymentDTO.PaymentResponse processRefund(PaymentDTO.RefundRequest refundRequest,
                                                   String originalGateway) {
        log.info("Processing refund for transaction: {} via gateway: {}",
                refundRequest.getOriginalTransactionId(), originalGateway);

        PaymentStrategy strategy = paymentStrategies.get(originalGateway);
        if (strategy == null) {
            throw new PaymentException("Original payment gateway not found: " + originalGateway,
                                     "GATEWAY_NOT_FOUND", originalGateway);
        }

        return strategy.processRefund(refundRequest);
    }

    /**
     * Gets all available payment methods for a specific gateway.
     *
     * @param gatewayName The gateway to check
     * @return List of supported payment methods
     */
    public List<PaymentDTO.PaymentMethod> getSupportedPaymentMethods(String gatewayName) {
        PaymentStrategy strategy = paymentStrategies.get(gatewayName);
        if (strategy == null) {
            return List.of();
        }

        return List.of(PaymentDTO.PaymentMethod.values())
                .stream()
                .filter(strategy::supportsPaymentMethod)
                .collect(Collectors.toList());
    }

    /**
     * Gets all available payment gateways.
     *
     * @return List of gateway names
     */
    public List<String> getAvailableGateways() {
        return List.copyOf(paymentStrategies.keySet());
    }

    /**
     * Selects the optimal payment strategy based on payment method and preferences.
     */
    private PaymentStrategy selectPaymentStrategy(PaymentDTO.PaymentMethod paymentMethod,
                                                 String preferredGateway) {
        // Use preferred gateway if specified and supports the payment method
        if (preferredGateway != null && paymentStrategies.containsKey(preferredGateway)) {
            PaymentStrategy preferred = paymentStrategies.get(preferredGateway);
            if (preferred.supportsPaymentMethod(paymentMethod)) {
                return preferred;
            }
        }

        // Use default gateway if it supports the payment method
        PaymentStrategy defaultStrategy = paymentStrategies.get(defaultGateway);
        if (defaultStrategy != null && defaultStrategy.supportsPaymentMethod(paymentMethod)) {
            return defaultStrategy;
        }

        // Find any gateway that supports the payment method
        return paymentStrategies.values().stream()
                .filter(strategy -> strategy.supportsPaymentMethod(paymentMethod))
                .findFirst()
                .orElseThrow(() -> new PaymentException(
                    "No gateway supports payment method: " + paymentMethod,
                    "UNSUPPORTED_METHOD", "ALL"));
    }
}
