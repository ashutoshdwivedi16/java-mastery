/**
 * PayPal implementation module — another SPI provider.
 *
 * This demonstrates that multiple modules can provide implementations
 * of the same service interface. At runtime, ServiceLoader discovers both.
 */
module com.example.payment.impl.paypal {
    requires com.example.payment.api;
    requires com.example.payment.util;

    provides com.example.payment.api.PaymentService
        with com.example.payment.impl.paypal.PayPalPaymentService;

    // Again: implementation package is NOT exported
}
