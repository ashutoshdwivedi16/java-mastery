# Java Platform Module System (JPMS) — Complete Demo

This directory contains a complete, runnable demonstration of the Java Platform Module System introduced in Java 9.

---

## What This Demo Shows

This is a **multi-module payment processing system** that demonstrates:

1. **Service Provider Interface (SPI) pattern** — decoupled plugin architecture
2. **Strong encapsulation** — implementation packages are invisible to consumers
3. **ServiceLoader-based discovery** — runtime plugin loading without compile-time dependencies
4. **Module directives** — `requires`, `exports`, `opens`, `uses`, `provides`, `requires transitive`
5. **True separation of API and implementation** — zero coupling between app and providers

---

## Module Structure

```
modules/
├── api/                           # Service interface (SPI)
│   ├── module-info.java           → exports API, uses PaymentService
│   └── com.example.payment.api/
│       ├── PaymentService.java
│       └── PaymentException.java
│
├── util/                          # Shared utilities
│   ├── module-info.java           → exports util package, NOT internal
│   └── com.example.payment.util/
│       ├── ValidationUtil.java    (exported — public API)
│       └── internal/
│           └── SecretHasher.java  (NOT exported — module-private)
│
├── impl.stripe/                   # Stripe provider (plugin)
│   ├── module-info.java           → provides PaymentService with StripePaymentService
│   └── com.example.payment.impl.stripe/
│       └── StripePaymentService.java  (NOT exported — discovered via ServiceLoader)
│
├── impl.paypal/                   # PayPal provider (plugin)
│   ├── module-info.java           → provides PaymentService with PayPalPaymentService
│   └── com.example.payment.impl.paypal/
│       └── PayPalPaymentService.java  (NOT exported)
│
└── app/                           # Main application
    ├── module-info.java           → requires api, uses PaymentService
    └── com.example.payment.app/
        └── PaymentApp.java
```

---

## Module Dependency Graph

```
app (com.example.payment.app)
  └─ requires api
       ├─ requires transitive java.logging   ← consumers of api get this for free
       └─ uses PaymentService

impl.stripe (com.example.payment.impl.stripe)
  ├─ requires api
  ├─ requires util
  └─ provides PaymentService with StripePaymentService

impl.paypal (com.example.payment.impl.paypal)
  ├─ requires api
  ├─ requires util
  └─ provides PaymentService with PayPalPaymentService

util (com.example.payment.util)
  └─ exports com.example.payment.util
       (but NOT com.example.payment.util.internal)
```

**Key insight:** The `app` module **does not** `requires impl.stripe` or `requires impl.paypal`.
Implementations are discovered at runtime via `ServiceLoader`. This is true plugin architecture.

---

## How to Run

```bash
# From the java-mastery root directory
bash compile_modules.sh
```

This script:
1. Compiles all 5 modules in dependency order
2. Places each module's compiled output in `out-modules/<module-name>/`
3. Runs the application with `--module-path out-modules`
4. ServiceLoader discovers both Stripe and PayPal implementations at runtime

**Manual compilation (if you want to do it step-by-step):**

```bash
# 1. Compile util (no dependencies)
javac -d out-modules/com.example.payment.util \
      src/main/java/modules/util/module-info.java \
      src/main/java/modules/util/com/example/payment/util/*.java \
      src/main/java/modules/util/com/example/payment/util/internal/*.java

# 2. Compile api (depends on nothing — java.logging is in JDK)
javac --module-path out-modules \
      -d out-modules/com.example.payment.api \
      src/main/java/modules/api/module-info.java \
      src/main/java/modules/api/com/example/payment/api/*.java

# 3. Compile impl.stripe (depends on api, util)
javac --module-path out-modules \
      -d out-modules/com.example.payment.impl.stripe \
      src/main/java/modules/impl.stripe/module-info.java \
      src/main/java/modules/impl.stripe/com/example/payment/impl/stripe/*.java

# 4. Compile impl.paypal (depends on api, util)
javac --module-path out-modules \
      -d out-modules/com.example.payment.impl.paypal \
      src/main/java/modules/impl.paypal/module-info.java \
      src/main/java/modules/impl.paypal/com/example/payment/impl/paypal/*.java

# 5. Compile app (depends on api)
javac --module-path out-modules \
      -d out-modules/com.example.payment.app \
      src/main/java/modules/app/module-info.java \
      src/main/java/modules/app/com/example/payment/app/*.java

# 6. Run
java --module-path out-modules \
     --module com.example.payment.app/com.example.payment.app.PaymentApp
```

---

## Key JPMS Concepts Demonstrated

### 1. `requires` — Declare Dependencies

```java
module com.example.payment.impl.stripe {
    requires com.example.payment.api;   // Compile + runtime dependency
    requires com.example.payment.util;  // Another dependency
}
```

### 2. `exports` — Public API

```java
module com.example.payment.api {
    exports com.example.payment.api;  // This package is visible to all modules
}
```

Packages **not** listed in `exports` are module-private — no other module can see them.

### 3. `requires transitive` — Implied Readability

```java
module com.example.payment.api {
    requires transitive java.logging;  // Consumers of this module get java.logging for free
    exports com.example.payment.api;
}
```

Why? Because `PaymentService.getLogger()` returns `java.util.logging.Logger`. If we didn't use `requires transitive`, consumers would get a compilation error when they call `getLogger()`.

**Rule:** Use `requires transitive` when your **public API** exposes types from a dependency.

### 4. `uses` and `provides` — Service Loader Pattern

**API module (consumer):**
```java
module com.example.payment.api {
    exports com.example.payment.api;
    uses com.example.payment.api.PaymentService;  // We will load implementations
}
```

**App module (also a consumer):**
```java
module com.example.payment.app {
    requires com.example.payment.api;
    uses com.example.payment.api.PaymentService;  // REQUIRED to call ServiceLoader.load()
}
```

**Provider module:**
```java
module com.example.payment.impl.stripe {
    requires com.example.payment.api;
    provides com.example.payment.api.PaymentService
        with com.example.payment.impl.stripe.StripePaymentService;
    // Note: com.example.payment.impl.stripe is NOT exported
}
```

**At runtime:**
```java
ServiceLoader<PaymentService> loader = ServiceLoader.load(PaymentService.class);
for (PaymentService svc : loader) {
    svc.processPayment(100.0, "USD", "tok_123");
}
```

ServiceLoader discovers all modules that `provides PaymentService` on the module path, even though the app module never `requires` them directly.

### 5. Strong Encapsulation — Non-Exported Packages

In the `util` module:
```java
module com.example.payment.util {
    exports com.example.payment.util;        // ValidationUtil is visible
    // com.example.payment.util.internal is NOT exported — no one can see SecretHasher
}
```

**Result:**
- `ValidationUtil` can be imported by any module that `requires com.example.payment.util`
- `SecretHasher` **cannot** be imported by any other module — compilation error
- Even reflection via `Class.forName()` will fail unless the module uses `opens`

This is **strong encapsulation** — the module system enforces true information hiding.

### 6. Non-Exported Provider Implementations

Both `StripePaymentService` and `PayPalPaymentService` are in packages that are **not exported**.

```java
// In impl.stripe/module-info.java
provides com.example.payment.api.PaymentService
    with com.example.payment.impl.stripe.StripePaymentService;
// Package com.example.payment.impl.stripe is NOT in any exports directive
```

**How does ServiceLoader instantiate the class if the package is not exported?**

The `provides ... with` directive gives ServiceLoader **special access** to instantiate the implementation class, without making the package broadly visible. This is a JVM-level privilege that only ServiceLoader gets.

**Result:** True plugin architecture. The app can use the plugin, but it cannot:
- Import the plugin class
- Call `new StripePaymentService()` directly
- Access any of the plugin's internal implementation details

---

## Common Pitfalls and Errors

### Error 1: Missing `uses` Declaration

```
java.util.ServiceConfigurationError: com.example.payment.api.PaymentService:
module com.example.payment.app does not declare `uses`
```

**Fix:** Add `uses com.example.payment.api.PaymentService;` to the app's `module-info.java`.

### Error 2: Trying to Access Non-Exported Package

```
package com.example.payment.impl.stripe is not visible
  (package com.example.payment.impl.stripe is declared in module
   com.example.payment.impl.stripe, which does not export it)
```

**Fix:** This is by design! The implementation is encapsulated. Access it via the `PaymentService` interface using ServiceLoader.

### Error 3: Missing `requires transitive`

```
error: cannot find symbol
  symbol:   class Logger
  location: interface PaymentService
```

This happens when a module's public API references a type from another module, but doesn't use `requires transitive`. Consumers of the API cannot see the referenced type.

**Fix:** Change `requires java.logging` to `requires transitive java.logging` in the API module.

### Error 4: Split Packages

```
Error: Package com.example.util found in modules com.example.payment.util and com.example.third.party
```

Two modules both define classes in the same package. This is **forbidden** in JPMS.

**Fix:** Refactor so each package lives entirely within one module.

---

## Inspecting Modules

### Describe a compiled module:
```bash
java --describe-module com.example.payment.api --module-path out-modules
```

Output:
```
com.example.payment.api
exports com.example.payment.api
requires java.base mandated
requires transitive java.logging
uses com.example.payment.api.PaymentService
```

### List module dependencies:
```bash
jdeps --module-path out-modules -s --module com.example.payment.app
```

### Check for JDK internal API usage:
```bash
jdeps --jdk-internals out-modules/com.example.payment.util
```

---

## Comparison: Before and After Modules

### Before JPMS (classpath)

```
app.jar
├─ com/example/app/Main.class
└─ depends on: stripe-impl.jar, api.jar, util.jar (implicit, via classpath order)

stripe-impl.jar
├─ com/example/stripe/StripePaymentService.class  (public — anyone can "new" this)
└─ depends on: api.jar, util.jar (implicit)

api.jar
├─ com/example/api/PaymentService.class
└─ META-INF/services/com.example.api.PaymentService  (lists StripePaymentService)
```

**Problems:**
- No explicit dependency declaration → runtime `NoClassDefFoundError` if something is missing
- No encapsulation → anyone can `new StripePaymentService()` directly
- Classpath ordering matters → shadowing bugs possible
- All public classes are globally visible

### After JPMS (module path)

```
com.example.payment.app (module)
├─ requires com.example.payment.api  (explicit)
└─ uses PaymentService (explicit)

com.example.payment.impl.stripe (module)
├─ requires com.example.payment.api (explicit)
├─ provides PaymentService with StripePaymentService (explicit)
└─ com.example.payment.impl.stripe package is NOT exported
     → StripePaymentService cannot be instantiated directly by other modules
```

**Benefits:**
- Explicit dependency declaration → startup failure if dependencies missing
- Strong encapsulation → implementation details are truly private
- No shadowing → each package must live in exactly one module
- ServiceLoader integration at the language level

---

## Real-World Use Cases

### 1. Plugin Architectures
IDEs (IntelliJ, Eclipse), build tools (Maven plugins), application servers (servlet containers) — all use SPI-based plugin discovery. JPMS makes this pattern type-safe and enforces encapsulation.

### 2. Library Modularization
Large libraries (Spring, Hibernate, Jackson) have been modularized. Instead of one giant JAR, they ship as multiple modules with explicit dependencies.

### 3. Custom Runtime Images
Use `jlink` to create a minimal JRE containing only the modules your application needs. A Spring Boot microservice that only needs `java.base`, `java.logging`, and `java.sql` can be packaged in a 40 MB runtime instead of a 300 MB JDK.

### 4. Preventing Internal API Usage
Companies can distribute SDKs as modules, ensuring clients cannot depend on internal packages. Before JPMS, "internal" packages were merely convention (`com.company.internal.*`) — nothing stopped usage. Now it's enforced by the JVM.

---

## Next Steps

1. **Add a third provider** — create `impl.crypto` module that provides `CryptoPaymentService`
2. **Introduce `opens`** — modify a module to allow framework reflection (e.g., for testing with Mockito)
3. **Create a `jlink` image** — use `jlink --add-modules com.example.payment.app --output custom-jre`
4. **Migrate a real project** — take an existing Maven multi-module project and add `module-info.java` files
5. **Explore automatic modules** — place a non-modular JAR on the module path and see how it behaves

---

## References

- [JEP 261: Module System](https://openjdk.org/jeps/261)
- [Oracle: Understanding Java 9 Modules](https://www.oracle.com/corporate/features/understanding-java-9-modules.html)
- [Baeldung: Java 9 Modularity](https://www.baeldung.com/java-9-modularity)
- [ServiceLoader JavaDoc](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ServiceLoader.html)
