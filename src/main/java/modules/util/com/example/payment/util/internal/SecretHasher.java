package com.example.payment.util.internal;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Internal utility — NOT exported by the module.
 *
 * This package (com.example.payment.util.internal) is NOT listed in any
 * "exports" directive in module-info.java, so it is module-private.
 *
 * Only code within the com.example.payment.util module can access this class.
 * No other module can see it, even if they "requires com.example.payment.util".
 *
 * This demonstrates strong encapsulation: internal implementation details
 * are truly private at the module level.
 */
public class SecretHasher {

    /**
     * Hash a secret value using SHA-256.
     * This is an internal helper — not part of the public API.
     */
    public static String hashSecret(String secret) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(secret.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
