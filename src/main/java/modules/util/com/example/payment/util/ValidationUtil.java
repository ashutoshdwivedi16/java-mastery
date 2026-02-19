package com.example.payment.util;

import java.util.Set;

/**
 * Public validation utilities — exported by the util module.
 * Any module that "requires com.example.payment.util" can use this class.
 */
public class ValidationUtil {

    private static final Set<String> SUPPORTED_CURRENCIES = Set.of("USD", "EUR", "GBP", "JPY");

    /**
     * Validate payment amount.
     */
    public static boolean isValidAmount(double amount) {
        return amount > 0 && amount < 1_000_000;
    }

    /**
     * Validate currency code.
     */
    public static boolean isValidCurrency(String currency) {
        return currency != null && SUPPORTED_CURRENCIES.contains(currency.toUpperCase());
    }

    /**
     * Validate card token format (simplified).
     */
    public static boolean isValidCardToken(String token) {
        return token != null && token.startsWith("tok_") && token.length() > 10;
    }
}
