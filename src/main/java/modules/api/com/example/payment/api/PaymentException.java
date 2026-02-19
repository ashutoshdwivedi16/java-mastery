package com.example.payment.api;

/**
 * Exception thrown when payment processing fails.
 * Part of the exported API.
 */
public class PaymentException extends Exception {

    private final String errorCode;

    public PaymentException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public PaymentException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return "PaymentException[" + errorCode + "]: " + getMessage();
    }
}
