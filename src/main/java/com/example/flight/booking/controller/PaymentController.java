package com.example.flight.booking.controller;

import com.example.flight.booking.dto.PaymentDTO;
import com.example.flight.booking.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing payment operations across multiple gateways.
 *
 * This controller provides endpoints for payment processing, verification,
 * and refunds using the Strategy pattern to support multiple payment
 * gateway aggregators like Razorpay, PayU, Paytm, etc.
 *
 * Key Features:
 * - Multi-gateway payment processing
 * - Payment verification and status checking
 * - Refund processing through original gateways
 * - Gateway selection and availability checking
 *
 * @author Flight Booking System
 * @version 1.0
 * @since 2024-12-01
 */
@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payment Management", description = "Payment processing and gateway management APIs")
@Slf4j
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /**
     * Processes a payment request through the optimal gateway.
     *
     * @param paymentRequest The payment request details
     * @return PaymentResponse with transaction details and status
     */
    @PostMapping("/process")
    @Operation(summary = "Process Payment", description = "Process payment through optimal gateway selection")
    public ResponseEntity<PaymentDTO.PaymentResponse> processPayment(
            @Valid @RequestBody PaymentDTO.PaymentRequest paymentRequest) {

        log.info("Processing payment request for order: {}", paymentRequest.getOrderId());

        try {
            PaymentDTO.PaymentResponse response = paymentService.processPayment(paymentRequest);
            log.info("Payment processed successfully: {}", response.getTransactionId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Payment processing failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Processes a payment request through a specific gateway.
     *
     * @param gatewayName The preferred payment gateway
     * @param paymentRequest The payment request details
     * @return PaymentResponse with transaction details and status
     */
    @PostMapping("/process/{gatewayName}")
    @Operation(summary = "Process Payment via Specific Gateway",
               description = "Process payment through a specified gateway")
    public ResponseEntity<PaymentDTO.PaymentResponse> processPaymentWithGateway(
            @Parameter(description = "Payment gateway name (RAZORPAY, PAYU, etc.)")
            @PathVariable String gatewayName,
            @Valid @RequestBody PaymentDTO.PaymentRequest paymentRequest) {

        log.info("Processing payment via {} for order: {}", gatewayName, paymentRequest.getOrderId());

        try {
            PaymentDTO.PaymentResponse response = paymentService.processPayment(paymentRequest, gatewayName.toUpperCase());
            log.info("Payment processed successfully via {}: {}", gatewayName, response.getTransactionId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Payment processing failed via {}: {}", gatewayName, e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Verifies payment status for a transaction.
     *
     * @param transactionId The transaction ID to verify
     * @param gatewayName Optional gateway name for targeted verification
     * @return PaymentResponse with current transaction status
     */
    @GetMapping("/verify/{transactionId}")
    @Operation(summary = "Verify Payment Status", description = "Verify payment status across gateways")
    public ResponseEntity<PaymentDTO.PaymentResponse> verifyPayment(
            @Parameter(description = "Transaction ID to verify")
            @PathVariable String transactionId,
            @Parameter(description = "Specific gateway to check (optional)")
            @RequestParam(required = false) String gatewayName) {

        log.info("Verifying payment: {} via gateway: {}", transactionId, gatewayName);

        try {
            PaymentDTO.PaymentResponse response = paymentService.verifyPayment(transactionId, gatewayName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Payment verification failed: {}", e.getMessage(), e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Processes a refund for a previous payment.
     *
     * @param refundRequest The refund request details
     * @param originalGateway The gateway used for original payment
     * @return PaymentResponse with refund status
     */
    @PostMapping("/refund/{originalGateway}")
    @Operation(summary = "Process Refund", description = "Process refund through original payment gateway")
    public ResponseEntity<PaymentDTO.PaymentResponse> processRefund(
            @Parameter(description = "Original payment gateway name")
            @PathVariable String originalGateway,
            @Valid @RequestBody PaymentDTO.RefundRequest refundRequest) {

        log.info("Processing refund for transaction: {} via gateway: {}",
                 refundRequest.getOriginalTransactionId(), originalGateway);

        try {
            PaymentDTO.PaymentResponse response = paymentService.processRefund(
                refundRequest, originalGateway.toUpperCase());
            log.info("Refund processed successfully: {}", response.getTransactionId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Refund processing failed: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Gets all available payment gateways.
     *
     * @return List of available gateway names
     */
    @GetMapping("/gateways")
    @Operation(summary = "Get Available Gateways", description = "List all configured payment gateways")
    public ResponseEntity<List<String>> getAvailableGateways() {
        List<String> gateways = paymentService.getAvailableGateways();
        return ResponseEntity.ok(gateways);
    }

    /**
     * Gets supported payment methods for a specific gateway.
     *
     * @param gatewayName The gateway to check
     * @return List of supported payment methods
     */
    @GetMapping("/gateways/{gatewayName}/methods")
    @Operation(summary = "Get Supported Payment Methods",
               description = "Get payment methods supported by a specific gateway")
    public ResponseEntity<List<PaymentDTO.PaymentMethod>> getSupportedPaymentMethods(
            @Parameter(description = "Payment gateway name")
            @PathVariable String gatewayName) {

        try {
            List<PaymentDTO.PaymentMethod> methods = paymentService.getSupportedPaymentMethods(gatewayName.toUpperCase());
            return ResponseEntity.ok(methods);
        } catch (Exception e) {
            log.error("Failed to get payment methods for gateway {}: {}", gatewayName, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
}
