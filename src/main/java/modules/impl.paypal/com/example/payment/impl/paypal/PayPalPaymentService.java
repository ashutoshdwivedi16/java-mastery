package com.example.payment.impl.paypal;

import com.example.payment.api.PaymentException;
import com.example.payment.api.PaymentService;
import com.example.payment.util.ValidationUtil;

/**
 * PayPal payment processor implementation.
 *
 * Like StripePaymentService, this is in a non-exported package
 * and can only be loaded via ServiceLoader.
 */
public class PayPalPaymentService implements PaymentService {

    @Override
    public String processPayment(double amount, String currency, String cardToken) throws PaymentException {
        getLogger().info("Processing PayPal payment: " + amount + " " + currency);

        if (!ValidationUtil.isValidAmount(amount)) {
            throw new PaymentException("INVALID_AMOUNT", "Amount must be positive: " + amount);
        }

        if (!ValidationUtil.isValidCurrency(currency)) {
            throw new PaymentException("INVALID_CURRENCY", "Unsupported currency: " + currency);
        }

        // Simulate PayPal API call
        String transactionId = "paypal_" + System.currentTimeMillis();

        getLogger().info("PayPal payment successful: " + transactionId);
        return transactionId;
    }

    @Override
    public String getProviderName() {
        return "PayPal";
    }
}
