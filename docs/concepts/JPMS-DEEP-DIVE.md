# Java Platform Module System — Deep Dive

## Table of Contents
1. [The Classpath Problem](#the-classpath-problem)
2. [Module Basics](#module-basics)
3. [Module Types](#module-types)
4. [Strong Encapsulation](#strong-encapsulation)
5. [ServiceLoader Pattern](#serviceloader-pattern)
6. [Migration Strategies](#migration-strategies)
7. [Common Pitfalls](#common-pitfalls)
8. [Senior Architect Questions](#senior-architect-questions)

---

## The Classpath Problem

Before Java 9, the classpath was a flat, ordered list of directories and JARs. This caused fundamental architectural problems:

### 1. No Encapsulation at JAR Boundaries

```java
// In myapp.jar
package com.mycompany.app;

public class MyApp {
    public static void main(String[] args) {
        // PROBLEM: Can access JDK internals directly
        sun.misc.Unsafe unsafe = sun.misc.Unsafe.getUnsafe();

        // PROBLEM: Can access any public class in any JAR on classpath
        // even if it's clearly internal implementation
        com.thirdparty.internal.DatabaseConnectionPool pool = ...;
    }
}
```

**Why this is bad:**
- Code couples to implementation details that carry no stability guarantee
- Library maintainers cannot evolve internal APIs without breaking unknown clients
- JDK could not remove or change internal APIs (e.g., `sun.misc.Unsafe`) without breaking the ecosystem

### 2. No Dependency Declaration

JARs have no machine-readable dependency metadata. Maven/Gradle know dependencies, but the JVM doesn't.

**Result:**
```
java -cp app.jar:lib1.jar com.example.Main
Exception in thread "main" java.lang.NoClassDefFoundError: com/thirdparty/Util
    at com.example.Main.doSomething(Main.java:15)
    ...
```

Dependency failures surface **at the moment the class is first used**, potentially deep in a call stack, not at startup.

### 3. JAR Hell / Classpath Shadowing

```
java -cp foo-1.0.jar:foo-2.0.jar:app.jar com.example.Main
```

If both `foo-1.0.jar` and `foo-2.0.jar` contain `com.thirdparty.Util`, the JVM silently uses whichever comes first. No warning, no error — just incorrect behavior if versions are incompatible.

### 4. Monolithic JDK

The entire Java standard library shipped as a single `rt.jar` (over 60 MB). Every application, no matter how minimal, dragged the full JDK. No way to create a custom runtime with only the necessary modules.

---

## Module Basics

### Module Descriptor: `module-info.java`

Sits at the **root** of the module's source directory:

```
src/
└── com.example.myapp/              ← module directory
    ├── module-info.java            ← MODULE DESCRIPTOR HERE
    └── com/example/myapp/
        └── Main.java
```

Example `module-info.java`:

```java
module com.example.myapp {
    // Dependencies
    requires java.sql;
    requires transitive java.logging;
    requires static com.example.optional;

    // Public API
    exports com.example.myapp.api;
    exports com.example.myapp.model to com.example.client;

    // Reflection access
    opens com.example.myapp.domain;
    opens com.example.myapp.config to spring.core;

    // Service loader
    uses com.example.spi.Plugin;
    provides com.example.spi.Plugin with com.example.myapp.impl.MyPlugin;
}
```

### Compilation and Execution

```bash
# Compile
javac --module-path libs -d out src/com.example.myapp/module-info.java \
                                 src/com.example.myapp/com/example/myapp/Main.java

# Run
java --module-path out --module com.example.myapp/com.example.myapp.Main
```

### Key Directives

| Directive | Meaning |
|-----------|---------|
| `requires M` | This module depends on module M (compile + runtime) |
| `requires transitive M` | This module depends on M, AND any module reading this also reads M |
| `requires static M` | Compile-time dependency, may be absent at runtime |
| `exports pkg` | Package pkg is accessible to all other modules |
| `exports pkg to M` | Package pkg is accessible only to module M (qualified export) |
| `opens pkg` | Package pkg is open for deep reflection at runtime (all modules) |
| `opens pkg to M` | Package pkg is open for reflection only to M |
| `open module` | All packages in the module are open for reflection |
| `uses S` | This module uses service S (ServiceLoader consumer) |
| `provides S with I` | This module provides implementation I for service S |

---

## Module Types

### 1. Named Modules

A JAR with `module-info.class` at its root, placed on the **module path**.

```java
module com.example.app {
    requires java.sql;
    exports com.example.api;
}
```

**Properties:**
- Has an explicit module name
- Strong encapsulation: only exported packages are visible
- Explicit dependencies via `requires`
- This is the target state for all code

### 2. Automatic Modules

A plain JAR (no `module-info.class`) placed on the **module path** (not classpath).

**Module name derivation:**
1. If JAR has `Automatic-Module-Name` manifest attribute → use that
2. Otherwise, derive from filename: `jackson-databind-2.15.0.jar` → `jackson.databind`

**Behavior:**
- **Exports all its packages** implicitly
- **Requires all other modules** on the module path implicitly
- Can read the unnamed module (classpath)
- Has **no encapsulation** — behaves like classpath

**Purpose:** Migration bridge. Lets you move JARs to the module path before they are fully modularized.

**WARNING:** Never publish a named module to Maven Central that `requires` an automatic module by its filename-derived name. If the library changes its JAR filename, the module name changes, breaking your consumers.

Library maintainers should set `Automatic-Module-Name` in `META-INF/MANIFEST.MF` **before** their library is fully modularized, to provide a stable name.

### 3. Unnamed Module

Everything on the **classpath** is loaded into a single synthetic "unnamed module."

**Properties:**
- **Exports all packages** to named modules
- **Reads all named modules**
- Named modules **cannot** `requires` the unnamed module (asymmetry is intentional)
- Within the unnamed module, classpath behavior continues unchanged (JAR hell still possible)

**Purpose:** Backward compatibility escape hatch. Lets old code coexist with modular code.

### Summary Table

| Type | Has `module-info`? | Placement | Encapsulation | Can be `required`? |
|------|-------------------|-----------|---------------|-------------------|
| Named | Yes | Module path | Strong | Yes |
| Automatic | No | Module path | None | Yes (but risky) |
| Unnamed | No | Classpath | None | No |

---

## Strong Encapsulation

### What It Means

A package that is **not** in any `exports` or `opens` directive is **module-private**. No other module can:
- Import classes from it
- Compile against it
- Access it via reflection (unless `opens` grants access)

This is enforced **at the JVM level**.

### Example

```java
// module com.example.lib
module com.example.lib {
    exports com.example.lib.api;   // public API
    // com.example.lib.internal is NOT exported — module-private
}
```

```java
// In another module
import com.example.lib.api.PublicClass;       // ✓ OK
import com.example.lib.internal.InternalUtil; // ✗ COMPILATION ERROR
```

Error:
```
package com.example.lib.internal is not visible
  (package com.example.lib.internal is declared in module com.example.lib,
   which does not export it)
```

### Reflection and `opens`

Before Java 9: `Field.setAccessible(true)` always succeeded.

After Java 9: Throws `InaccessibleObjectException` if:
- The field is in a package that is **not** `opens`-ed to the caller's module
- And no `--add-opens` JVM flag grants access

**Fix 1:** Add `opens` to `module-info.java`:

```java
module com.example.app {
    opens com.example.app.domain to spring.core;
}
```

**Fix 2:** Use `--add-opens` at JVM startup (temporary workaround):

```
java --add-opens com.example.app/com.example.app.domain=ALL-UNNAMED ...
```

### `exports` vs. `opens`

| Directive | Compile-time access | Runtime access | Deep reflection |
|-----------|---------------------|----------------|-----------------|
| `exports pkg` | ✓ | ✓ | ✗ |
| `opens pkg` | ✗ | ✓ | ✓ |
| `exports` + `opens` | ✓ | ✓ | ✓ |

**When to use `opens`:**
- Frameworks need to reflectively access private fields (Spring, Hibernate, Jackson)
- JPA entities with private fields
- Testing frameworks (JUnit, Mockito)

**When NOT to use `opens`:**
- If you can redesign to avoid reflection (preferred)
- If you can use public API instead

---

## ServiceLoader Pattern

JPMS has first-class support for the Service Provider Interface (SPI) pattern.

### Without Modules (Pre-Java 9)

**1. Define interface:**
```java
package com.example.api;
public interface PaymentProcessor {
    void charge(double amount);
}
```

**2. Implement in a JAR:**
```java
package com.example.stripe;
public class StripeProcessor implements PaymentProcessor {
    public void charge(double amount) { ... }
}
```

**3. Register in `META-INF/services/com.example.api.PaymentProcessor`:**
```
com.example.stripe.StripeProcessor
```

**4. Load at runtime:**
```java
ServiceLoader<PaymentProcessor> loader = ServiceLoader.load(PaymentProcessor.class);
for (PaymentProcessor p : loader) {
    p.charge(100);
}
```

**Problems:**
- String-based registration in text files → typos not caught until runtime
- Provider package must be public → cannot encapsulate implementation
- No compile-time validation

### With Modules (Java 9+)

**API module:**
```java
module com.example.api {
    exports com.example.api;
    uses com.example.api.PaymentProcessor;  // Declares we will load implementations
}
```

**Provider module:**
```java
module com.example.stripe {
    requires com.example.api;
    provides com.example.api.PaymentProcessor
        with com.example.stripe.StripeProcessor;
    // com.example.stripe is NOT exported
}
```

**Consumer module:**
```java
module com.example.app {
    requires com.example.api;
    uses com.example.api.PaymentProcessor;  // REQUIRED to call ServiceLoader.load()
}
```

**Benefits:**
- `provides ... with` is **type-checked at compile time**
- Provider implementation package can be **non-exported** — true encapsulation
- ServiceLoader gets special access to instantiate the class without the package being visible
- No text files required (though `META-INF/services/` still works for backward compat)

### How ServiceLoader Works

When you call `ServiceLoader.load(PaymentProcessor.class)`, the module system:
1. Finds all modules on the module path that have `provides PaymentProcessor with <impl>`
2. Instantiates each implementation via its no-arg constructor
3. Returns them in an iterator

**Critical:** The calling module must have `uses PaymentProcessor` in its `module-info.java`. Otherwise:

```
java.util.ServiceConfigurationError: com.example.api.PaymentProcessor:
module com.example.app does not declare `uses`
```

---

## Migration Strategies

### Bottom-Up Migration

1. Start with **leaf modules** — libraries with no dependencies on your other code
2. Add `module-info.java` to them → they become named modules
3. Work up the dependency tree
4. Everything not yet modularized stays on the classpath (unnamed module)

**Pros:** Safe, incremental, works well for library authors
**Cons:** Slow, top-level app gets modularized last

### Top-Down Migration

1. Place **all JARs** on the module path immediately
2. Non-modularized JARs become automatic modules
3. Add `module-info.java` to your own modules, starting from the top-level app
4. Use automatic module dependencies as stepping stones

**Pros:** Fast, locks down your own code boundaries quickly
**Cons:** Risky if third-party JARs have split packages or other issues

### Hybrid / Incremental (Most Common)

1. Keep **legacy third-party JARs** on the classpath (unnamed module)
2. Move **well-maintained libraries** to the module path as automatic modules
3. Convert **your own modules** one at a time, using `--add-exports` / `--add-opens` as temporary workarounds
4. Gradually upgrade third-party libraries to modular versions

### Key Tools

```bash
# Find JDK internal API usage
jdeps --jdk-internals myapp.jar

# Analyze dependencies
jdeps --list-deps myapp.jar
jdeps --print-module-deps myapp.jar  # For jlink input

# Generate candidate module-info.java
jdeps --generate-module-info out myapp.jar

# Validate a module descriptor
jdeps --check com.example.mymodule --module-path mods
```

---

## Common Pitfalls

### 1. Split Packages

**Error:**
```
Error: Package com.example.util found in modules com.example.core and com.example.extras
```

Two modules both contain the same package. **Forbidden** in JPMS.

**Fix:**
- Merge the modules
- Refactor packages so each lives in one module
- Upgrade libraries to versions where maintainers resolved the split

### 2. Circular Dependencies

Named modules cannot have circular dependencies. The module system detects and rejects them at startup.

**Error:**
```
Error: Module com.example.a requires com.example.b which requires com.example.a
```

**Fix:** Introduce a third module that both depend on, or merge the modules.

### 3. Missing `requires transitive`

**Scenario:** Module A's public API returns a type from module B. Module C requires A.

```java
// Module A
module com.example.a {
    requires java.sql;  // WRONG — should be "requires transitive"
    exports com.example.a;
}

public interface Service {
    java.sql.Connection getConnection();  // Returns type from java.sql
}
```

```java
// Module C
module com.example.c {
    requires com.example.a;
    // Does NOT require java.sql explicitly
}

Connection conn = service.getConnection();  // COMPILATION ERROR
```

**Fix:** Change to `requires transitive java.sql` in module A.

### 4. Forgetting `uses` When Calling ServiceLoader

```java
module com.example.app {
    requires com.example.api;
    // Missing: uses com.example.api.PaymentService;
}
```

**Error at runtime:**
```
java.util.ServiceConfigurationError: module com.example.app does not declare `uses`
```

**Fix:** Add `uses com.example.api.PaymentService;`

### 5. Module Hell (Automatic Module Name Instability)

Publishing a modular JAR that `requires` an automatic module by its **filename-derived** name:

```java
module com.example.mylib {
    requires jackson.databind;  // Derived from jackson-databind-2.15.0.jar
}
```

If the library updates to `jackson-databind-2.16.0.jar`, the filename changes → module name might change → **your consumers break**.

**Fix:** Only `requires` automatic modules that set `Automatic-Module-Name` manifest attribute.

---

## Senior Architect Questions

Here are 10 critical questions (from the full list of 35 earlier) that senior architects must be able to answer:

### 1. What problem does `requires transitive` solve?

When module A's **public API** exposes types from module B, consumers of A need access to B. Without `requires transitive`, every consumer must explicitly `requires B`, which leaks implementation details and creates coupling.

Example: API module exposes `java.sql.Connection` in its interface. If it only did `requires java.sql`, consumers would get compilation errors when calling methods that return `Connection`. `requires transitive java.sql` solves this.

### 2. Explain the unnamed module asymmetry.

The unnamed module (classpath) can **read** all named modules. Named modules **cannot** `requires` the unnamed module.

**Why?** The unnamed module represents legacy, non-modular code. It's the backward-compatibility escape hatch. Allowing named modules to depend on it would defeat the purpose of modularization — you'd be coupling modular code to the unstructured classpath.

### 3. How does ServiceLoader instantiate a class in a non-exported package?

The `provides ... with` directive gives `ServiceLoader` **special JVM-level access** to instantiate the implementation class, even though the package is not exported. This is a privilege that only ServiceLoader has — other modules cannot access the class.

This achieves true plugin encapsulation: consumers can use the plugin via its interface, but cannot import, instantiate, or couple to the concrete implementation class.

### 4. What is a split package and why is it forbidden?

A split package is when two modules both contain classes in the same package (e.g., both have `com.example.util.Helper`).

JPMS enforces a **one-to-one mapping** between packages and modules. When the JVM needs to load a class from `com.example.util`, it looks up which module owns that package. If two modules claim it, resolution fails.

**Why forbidden?** Prevents ambiguity, shadowing, and version conflicts. Forces clean module boundaries.

### 5. What is the difference between `--add-exports` and `--add-opens`?

- `--add-exports M/pkg=target` → Makes package `pkg` from module `M` accessible for **compilation and normal access** to module `target`
- `--add-opens M/pkg=target` → Makes package `pkg` from module `M` accessible for **deep reflection** (setAccessible) to module `target`

Both bypass strong encapsulation. Use `--add-exports` for API access workarounds, `--add-opens` for reflection workarounds (e.g., frameworks).

Both should be **temporary** — the long-term fix is to add proper `exports` / `opens` in the module descriptor or redesign to avoid the need.

### 6. Can you create a custom JRE with jlink?

Yes. `jlink` creates a custom runtime image containing only the modules your application needs:

```bash
jlink --module-path $JAVA_HOME/jmods:mods \
      --add-modules com.example.app \
      --output custom-runtime \
      --compress=2 \
      --strip-debug
```

**Requirements:**
- Application and **all its dependencies** must be named modules (no automatic modules on the module path)
- Results in a 25-50 MB runtime vs. 300+ MB for a full JDK

**Use case:** Containerized microservices where image size matters.

### 7. What is Module Hell and how do you prevent it?

Module Hell arises when a published modular JAR `requires` an automatic module by its **filename-derived** name. If the library later changes its filename (e.g., version bump from `lib-1.0.jar` to `lib-2.0.jar`), the module name changes, breaking consumers.

**Prevention:**
- As a **library author:** Set `Automatic-Module-Name` in your manifest **before** going fully modular, so consumers can depend on a stable name
- As a **consumer:** Only `requires` automatic modules that have `Automatic-Module-Name` set. Avoid filename-derived names in published artifacts.

### 8. How does JPMS relate to microservice architecture?

**Short answer:** They solve different problems.

- **JPMS:** Modularization **within** a single application (compile-time/runtime boundaries within one JVM)
- **Microservices:** Modularization **across** applications (network boundaries, separate deployments)

JPMS modules are **not** a microservice boundary. You can have a monolithic application with dozens of JPMS modules, or a microservice with no JPMS modules.

**Where they intersect:** JPMS + jlink can create minimal runtime images for containerized microservices, reducing image size.

### 9. What happens if you call setAccessible(true) on a private field in a non-opened package?

**Post-Java 9:** Throws `InaccessibleObjectException` unless:
- The package is `opens`-ed to the calling module, or
- The `--add-opens` JVM flag grants access

**Before Java 9:** Always succeeded.

This is the **primary breaking change** in JPMS. Frameworks (Spring, Hibernate, Jackson) that use reflection broke until they were updated to handle strong encapsulation.

### 10. Should DDD bounded contexts map to JPMS modules?

**Guideline:** Often yes, but not always.

**Pros of aligning modules with bounded contexts:**
- Strong encapsulation enforces domain boundaries
- Module dependencies mirror domain relationships
- Prevents accidental coupling across contexts

**Cons:**
- Too fine-grained modules increase build complexity
- Not all bounded contexts are large enough to justify a module
- Overly granular modules can make IDE navigation harder

**Practical approach:** Start with one module per bounded context. If a context is very large, consider splitting it. If a context is tiny, consider grouping related contexts into one module.

---

## Summary

JPMS solves real problems:
- **Encapsulation** — internal APIs are truly private
- **Explicit dependencies** — no more runtime NoClassDefFoundError surprises
- **Reliable configuration** — split packages and circular dependencies detected at startup
- **Custom runtimes** — jlink enables minimal JRE images

But it comes with migration cost:
- Strong encapsulation breaks reflection-heavy frameworks
- Automatic modules are a leaky abstraction
- Split packages in legacy code require refactoring

For new projects starting from scratch, adopt JPMS from day one. For legacy projects, migrate incrementally, prioritizing your own code over third-party dependencies.
