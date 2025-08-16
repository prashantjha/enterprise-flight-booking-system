package com.example.flight.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Data Transfer Objects for Payment operations.
 *
 * Contains request/response models for payment processing,
 * refunds, and transaction management across different
 * payment gateway providers.
 */
public class PaymentDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentRequest {
        private String orderId;
        private Double amount;
        private String currency;
        private PaymentMethod paymentMethod;
        private CustomerInfo customerInfo;
        private PaymentDetails paymentDetails;
        private String callbackUrl;
        private Map<String, String> metadata;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CustomerInfo {
            private String customerId;
            private String name;
            private String email;
            private String phone;
            private String address;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class PaymentDetails {
            // For Card Payments
            private String cardNumber;
            private String expiryMonth;
            private String expiryYear;
            private String cvv;
            private String cardHolderName;

            // For UPI Payments
            private String upiId;

            // For Net Banking
            private String bankCode;

            // For Wallet Payments
            private String walletType;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentResponse {
        private String transactionId;
        private String gatewayTransactionId;
        private String orderId;
        private PaymentStatus status;
        private Double amount;
        private String currency;
        private String gatewayName;
        private LocalDateTime transactionTime;
        private String failureReason;
        private String paymentUrl; // For redirect-based payments
        private Map<String, String> gatewayResponse;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefundRequest {
        private String originalTransactionId;
        private String orderId;
        private Double refundAmount;
        private String reason;
        private Map<String, String> metadata;
    }

    public enum PaymentMethod {
        CREDIT_CARD,
        DEBIT_CARD,
        NET_BANKING,
        UPI,
        WALLET,
        EMI
    }

    public enum PaymentStatus {
        PENDING,
        PROCESSING,
        SUCCESS,
        FAILED,
        CANCELLED,
        REFUNDED,
        PARTIAL_REFUND
    }
}
