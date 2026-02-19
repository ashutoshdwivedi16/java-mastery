package com.example.payment.api;

import java.util.logging.Logger;

/**
 * Service Provider Interface (SPI) for payment processing.
 *
 * Multiple implementations can be provided by different modules.
 * The API module exposes this interface but has no implementation.
 */
public interface PaymentService {

    /**
     * Process a payment transaction.
     *
     * @param amount Amount to charge
     * @param currency Currency code (USD, EUR, etc.)
     * @param cardToken Tokenized card identifier
     * @return Transaction ID if successful
     * @throws PaymentException if payment fails
     */
    String processPayment(double amount, String currency, String cardToken) throws PaymentException;

    /**
     * Get the provider name (e.g., "Stripe", "PayPal").
     */
    String getProviderName();

    /**
     * Get the logger for this service.
     * Note: Logger is from java.logging, which is "requires transitive" in module-info.
     * This means consumers of this API automatically get readability of java.logging.
     */
    default Logger getLogger() {
        return Logger.getLogger(getClass().getName());
    }
}
