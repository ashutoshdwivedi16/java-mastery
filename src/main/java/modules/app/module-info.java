/**
 * Application module — the root module that launches the application.
 *
 * Key points:
 * - REQUIRES the API module (to use PaymentService interface)
 * - Does NOT require impl.stripe or impl.paypal directly
 * - The implementations are discovered at runtime via ServiceLoader
 * - This achieves true decoupling: app code never sees concrete implementation classes
 *
 * To run this module:
 *   javac --module-path mods -d mods/com.example.payment.app \
 *         src/main/java/modules/app/module-info.java \
 *         src/main/java/modules/app/com/example/payment/app/PaymentApp.java
 *
 *   java --module-path mods \
 *        --module com.example.payment.app/com.example.payment.app.PaymentApp
 *
 * The --module-path must include all modules (api, util, impl.stripe, impl.paypal, app).
 * ServiceLoader will discover all "provides" implementations on the module path.
 */
module com.example.payment.app {
    requires com.example.payment.api;

    // CRITICAL: Must declare "uses" when calling ServiceLoader.load()
    // This tells the module system that we will be looking up implementations at runtime
    uses com.example.payment.api.PaymentService;

    // Note: We do NOT require impl.stripe or impl.paypal
    // ServiceLoader finds them via "provides" declarations
}
