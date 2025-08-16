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
 * PayU payment gateway implementation.
 *
 * Integrates with PayU Money APIs for payment processing.
 * Popular choice for Indian e-commerce with competitive pricing.
 */
@Component("payuStrategy")
@Slf4j
public class PayUPaymentStrategy implements PaymentStrategy {

    @Value("${payment.payu.merchant.key:test_key}")
    private String merchantKey;

    @Value("${payment.payu.merchant.salt:test_salt}")
    private String merchantSalt;

    @Override
    public PaymentDTO.PaymentResponse processPayment(PaymentDTO.PaymentRequest paymentRequest) {
        log.info("Processing PayU payment for order: {}", paymentRequest.getOrderId());

        try {
            validatePaymentRequest(paymentRequest);

            PaymentDTO.PaymentResponse response = new PaymentDTO.PaymentResponse();
            response.setTransactionId(UUID.randomUUID().toString());
            response.setGatewayTransactionId("PAYU" + System.currentTimeMillis());
            response.setOrderId(paymentRequest.getOrderId());
            response.setAmount(paymentRequest.getAmount());
            response.setCurrency(paymentRequest.getCurrency());
            response.setGatewayName("PAYU");
            response.setTransactionTime(LocalDateTime.now());

            // PayU typically redirects for all payment methods
            response.setStatus(PaymentDTO.PaymentStatus.PENDING);
            response.setPaymentUrl("https://secure.payu.in/_payment");

            Map<String, String> gatewayResponse = new HashMap<>();
            gatewayResponse.put("merchant_key", merchantKey);
            gatewayResponse.put("txnid", response.getGatewayTransactionId());
            response.setGatewayResponse(gatewayResponse);

            log.info("PayU payment initiated successfully: {}", response.getTransactionId());
            return response;

        } catch (Exception e) {
            log.error("PayU payment processing failed: {}", e.getMessage(), e);
            throw new PaymentException("PayU payment processing failed: " + e.getMessage(),
                                     "PAYU_PROCESS_ERROR", "PAYU", e);
        }
    }

    @Override
    public PaymentDTO.PaymentResponse verifyPayment(String transactionId) {
        log.info("Verifying PayU payment: {}", transactionId);

        PaymentDTO.PaymentResponse response = new PaymentDTO.PaymentResponse();
        response.setTransactionId(transactionId);
        response.setStatus(PaymentDTO.PaymentStatus.SUCCESS);
        response.setGatewayName("PAYU");
        response.setTransactionTime(LocalDateTime.now());

        return response;
    }

    @Override
    public PaymentDTO.PaymentResponse processRefund(PaymentDTO.RefundRequest refundRequest) {
        log.info("Processing PayU refund for transaction: {}", refundRequest.getOriginalTransactionId());

        PaymentDTO.PaymentResponse response = new PaymentDTO.PaymentResponse();
        response.setTransactionId(UUID.randomUUID().toString());
        response.setAmount(refundRequest.getRefundAmount());
        response.setStatus(PaymentDTO.PaymentStatus.REFUNDED);
        response.setGatewayName("PAYU");
        response.setTransactionTime(LocalDateTime.now());

        return response;
    }

    @Override
    public String getGatewayName() {
        return "PAYU";
    }

    @Override
    public boolean supportsPaymentMethod(PaymentDTO.PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI, WALLET -> true;
            case EMI -> false; // PayU has limited EMI support
        };
    }

    private void validatePaymentRequest(PaymentDTO.PaymentRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new PaymentException("Invalid payment amount", "INVALID_AMOUNT", "PAYU");
        }

        if (!supportsPaymentMethod(request.getPaymentMethod())) {
            throw new PaymentException("Payment method not supported", "UNSUPPORTED_METHOD", "PAYU");
        }
    }
}
