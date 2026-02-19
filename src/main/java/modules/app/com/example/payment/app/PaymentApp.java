package com.example.payment.app;

import com.example.payment.api.PaymentException;
import com.example.payment.api.PaymentService;

import java.util.ServiceLoader;
import java.util.logging.Logger;

/**
 * Main application — demonstrates ServiceLoader-based plugin discovery.
 *
 * This application:
 * 1. Discovers all PaymentService implementations on the module path
 * 2. Processes payments using each available provider
 * 3. Never imports or references concrete implementation classes
 *
 * Strong encapsulation guarantees:
 * - Cannot do "new StripePaymentService()" — that class is not visible
 * - Cannot access internal packages of impl.stripe or impl.paypal
 * - Can only interact with implementations via the PaymentService interface
 */
public class PaymentApp {

    private static final Logger LOGGER = Logger.getLogger(PaymentApp.class.getName());

    public static void main(String[] args) {
        System.out.println("=".repeat(70));
        System.out.println("Java 9 Module System (JPMS) — ServiceLoader Demo");
        System.out.println("=".repeat(70));

        // Discover all PaymentService implementations on the module path
        ServiceLoader<PaymentService> loader = ServiceLoader.load(PaymentService.class);

        System.out.println("\n--- Discovered Payment Providers ---");
        loader.stream()
              .map(ServiceLoader.Provider::type)
              .forEach(clazz -> System.out.println("  Found: " + clazz.getName()));

        // Process a payment with each available provider
        System.out.println("\n--- Processing Payments ---");

        for (PaymentService service : loader) {
            System.out.println("\nProvider: " + service.getProviderName());
            System.out.println("  Class: " + service.getClass().getName());
            System.out.println("  Module: " + service.getClass().getModule().getName());

            try {
                String txnId = service.processPayment(99.99, "USD", "tok_abc123");
                System.out.println("  SUCCESS: Transaction ID = " + txnId);
            } catch (PaymentException e) {
                System.err.println("  FAILED: " + e);
            }
        }

        // Demonstrate strong encapsulation
        System.out.println("\n--- Strong Encapsulation Demo ---");
        demonstrateEncapsulation();

        System.out.println("\n" + "=".repeat(70));
        System.out.println("Key Takeaways:");
        System.out.println("  1. ServiceLoader discovers implementations via 'provides' directive");
        System.out.println("  2. App module never requires impl.stripe or impl.paypal directly");
        System.out.println("  3. Implementation classes are in non-exported packages");
        System.out.println("  4. Cannot 'new StripePaymentService()' from app code");
        System.out.println("  5. True plugin architecture with zero compile-time coupling");
        System.out.println("=".repeat(70));
    }

    /**
     * Demonstrate that we CANNOT access implementation classes directly.
     * Uncommenting any of these lines will cause a compilation error.
     */
    private static void demonstrateEncapsulation() {
        System.out.println("Attempting to access implementation classes directly...\n");

        // COMPILATION ERROR: package com.example.payment.impl.stripe is not visible
        // var stripe = new com.example.payment.impl.stripe.StripePaymentService();

        // COMPILATION ERROR: package com.example.payment.impl.paypal is not visible
        // var paypal = new com.example.payment.impl.paypal.PayPalPaymentService();

        // COMPILATION ERROR: package com.example.payment.util.internal is not visible
        // String hash = com.example.payment.util.internal.SecretHasher.hashSecret("test");

        System.out.println("  ✓ Cannot instantiate StripePaymentService directly");
        System.out.println("  ✓ Cannot instantiate PayPalPaymentService directly");
        System.out.println("  ✓ Cannot access SecretHasher from util.internal package");
        System.out.println("\n  All implementation details are properly encapsulated!");
    }
}
