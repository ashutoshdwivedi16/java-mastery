/**
 * Stripe implementation module.
 *
 * Key points:
 * - REQUIRES the API module to implement its interface
 * - PROVIDES an implementation via ServiceLoader (SPI provider)
 * - Does NOT export the implementation package — it's encapsulated
 * - The "provides ... with" directive gives ServiceLoader special access
 *   to instantiate StripePaymentService without exporting the package
 */
module com.example.payment.impl.stripe {
    requires com.example.payment.api;
    requires com.example.payment.util;  // shared utility module

    // Service provider — implementation class is NOT exported
    // ServiceLoader can still instantiate it via the "provides" directive
    provides com.example.payment.api.PaymentService
        with com.example.payment.impl.stripe.StripePaymentService;

    // Note: com.example.payment.impl.stripe is NOT in any exports directive
    // This means no other module can directly "new StripePaymentService()"
    // Only ServiceLoader can access it.
}
