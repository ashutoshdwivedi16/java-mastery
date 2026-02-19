/**
 * Shared utility module.
 *
 * Demonstrates:
 * - A module with NO service provider role — just a library
 * - Exports a single package to all modules
 * - Has an internal package (com.example.payment.util.internal) that is NOT exported
 */
module com.example.payment.util {

    // Export public utilities
    exports com.example.payment.util;

    // com.example.payment.util.internal is NOT exported — module-private
    // Only code within this module can use classes in the internal package
}
