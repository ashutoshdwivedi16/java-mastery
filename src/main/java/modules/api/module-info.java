/**
 * API module — defines the service interface.
 *
 * This module:
 * - Exports the public API package to all modules
 * - Declares it USES a payment service (SPI consumer)
 * - Uses "requires transitive" for java.logging so consumers don't need to explicitly require it
 */
module com.example.payment.api {
    // Transitive: API exposes Logger in PaymentService interface
    // Any module reading this API can access java.logging types without explicit requires
    requires transitive java.logging;

    // Export the public API — all modules can read this
    exports com.example.payment.api;

    // Service consumer — we will load implementations via ServiceLoader
    uses com.example.payment.api.PaymentService;
}
