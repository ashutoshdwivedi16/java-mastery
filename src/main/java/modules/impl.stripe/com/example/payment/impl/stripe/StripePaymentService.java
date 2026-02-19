package com.example.payment.impl.stripe;

import com.example.payment.api.PaymentException;
import com.example.payment.api.PaymentService;
import com.example.payment.util.ValidationUtil;

/**
 * Stripe payment processor implementation.
 *
 * This class is in a NON-EXPORTED package.
 * It can only be instantiated by ServiceLoader via the "provides ... with" directive.
 * No other module can directly access this class.
 */
public class StripePaymentService implements PaymentService {

    @Override
    public String processPayment(double amount, String currency, String cardToken) throws PaymentException {
        getLogger().info("Processing Stripe payment: " + amount + " " + currency);

        // Use utility from shared util module
        if (!ValidationUtil.isValidAmount(amount)) {
            throw new PaymentException("INVALID_AMOUNT", "Amount must be positive: " + amount);
        }

        if (!ValidationUtil.isValidCurrency(currency)) {
            throw new PaymentException("INVALID_CURRENCY", "Unsupported currency: " + currency);
        }

        // Simulate Stripe API call
        String transactionId = "stripe_" + System.currentTimeMillis();

        getLogger().info("Stripe payment successful: " + transactionId);
        return transactionId;
    }

    @Override
    public String getProviderName() {
        return "Stripe";
    }

    // Internal helper method — not part of the API contract
    // This method is completely invisible to other modules
    private void logInternalMetrics(double amount) {
        getLogger().fine("Internal metrics: amount=" + amount);
    }
}
