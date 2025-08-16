package com.example.flight.booking.service.payment;

/**
 * Custom exception for payment processing errors.
 *
 * This exception is thrown when payment operations fail,
 * providing specific error codes and messages for different
 * failure scenarios across payment gateways.
 */
public class PaymentException extends RuntimeException {

    private final String errorCode;
    private final String gatewayName;

    public PaymentException(String message, String errorCode, String gatewayName) {
        super(message);
        this.errorCode = errorCode;
        this.gatewayName = gatewayName;
    }

    public PaymentException(String message, String errorCode, String gatewayName, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.gatewayName = gatewayName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getGatewayName() {
        return gatewayName;
    }
}
