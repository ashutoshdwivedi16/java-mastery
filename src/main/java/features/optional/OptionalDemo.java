package features.optional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Feature 8: Optional Enhancements (Java 9-11)
 *
 * Covers modern Optional methods added since Java 8:
 * - ifPresentOrElse (Java 9)
 * - or() (Java 9)
 * - stream() (Java 9)
 * - isEmpty() (Java 11)
 */
public class OptionalDemo {

    record User(String name, String email) {}
    record Order(int id, String userId, double amount) {}

    static Optional<User> findUser(String id) {
        return switch (id) {
            case "u1" -> Optional.of(new User("Alice", "alice@example.com"));
            case "u2" -> Optional.of(new User("Bob",   "bob@example.com"));
            default   -> Optional.empty();
        };
    }

    static Optional<Order> findOrder(String userId) {
        return switch (userId) {
            case "u1" -> Optional.of(new Order(101, "u1", 250.00));
            default   -> Optional.empty();
        };
    }

    // --- 8A: Basic Optional operations ---
    static void basicOperations() {
        System.out.println("\n--- 8A: Basic Optional Operations ---");

        Optional<User> user = findUser("u1");
        Optional<User> noUser = findUser("unknown");

        // isPresent / isEmpty (Java 11)
        System.out.println("isPresent  : " + user.isPresent());
        System.out.println("isEmpty    : " + noUser.isEmpty());

        // get() — only safe after isPresent check; prefer orElse / orElseGet
        System.out.println("get()      : " + user.get().name());

        // orElse — provide a default value (always evaluated)
        User defaultUser = noUser.orElse(new User("Guest", "guest@example.com"));
        System.out.println("orElse     : " + defaultUser.name());

        // orElseGet — lazy: supplier only called if empty (prefer this for expensive defaults)
        User lazyDefault = noUser.orElseGet(() -> new User("Lazy Guest", ""));
        System.out.println("orElseGet  : " + lazyDefault.name());

        // orElseThrow — throw if empty
        try {
            noUser.orElseThrow(() -> new RuntimeException("User not found"));
        } catch (RuntimeException e) {
            System.out.println("orElseThrow: " + e.getMessage());
        }
    }

    // --- 8B: ifPresentOrElse (Java 9) ---
    static void ifPresentOrElse() {
        System.out.println("\n--- 8B: ifPresentOrElse (Java 9) ---");

        // Old way required two separate branches
        Optional<User> user = findUser("u1");
        user.ifPresentOrElse(
            u -> System.out.println("Found user : " + u.name()),
            ()  -> System.out.println("User not found")
        );

        findUser("missing").ifPresentOrElse(
            u -> System.out.println("Found user : " + u.name()),
            ()  -> System.out.println("User not found (as expected)")
        );
    }

    // --- 8C: map, flatMap, filter ---
    static void transformations() {
        System.out.println("\n--- 8C: map / flatMap / filter ---");

        // map — transform the value inside Optional
        Optional<String> email = findUser("u1").map(User::email);
        System.out.println("map(email)  : " + email);

        Optional<String> domain = findUser("u1")
                .map(User::email)
                .map(e -> e.substring(e.indexOf('@') + 1));
        System.out.println("Email domain: " + domain.orElse("unknown"));

        // filter — keep value only if predicate passes
        Optional<User> alice = findUser("u1").filter(u -> u.name().startsWith("A"));
        Optional<User> filtered = findUser("u2").filter(u -> u.name().startsWith("A"));
        System.out.println("filter(A*)  : " + alice.map(User::name).orElse("none"));
        System.out.println("filter(A*)  : " + filtered.map(User::name).orElse("none"));

        // flatMap — avoids Optional<Optional<>>
        Optional<Double> orderAmount = findUser("u1")
                .map(User::name)
                .flatMap(name -> findOrder("u1"))
                .map(Order::amount);
        System.out.println("flatMap order amount: " + orderAmount.map(a -> "$" + a).orElse("none"));
    }

    // --- 8D: or() — chain fallback Optionals (Java 9) ---
    static void orMethod() {
        System.out.println("\n--- 8D: or() — Fallback Optional (Java 9) ---");

        // or() returns this Optional if non-empty, else supplier's Optional
        Optional<User> primaryUser   = findUser("missing");
        Optional<User> fallbackUser  = findUser("u2");
        Optional<User> defaultGuest  = Optional.of(new User("Guest", "guest@example.com"));

        // Chain of fallbacks
        Optional<User> resolved = primaryUser
                .or(() -> fallbackUser)      // try fallback
                .or(() -> defaultGuest);     // last resort

        System.out.println("Resolved user: " + resolved.map(User::name).orElse("none"));

        // Another example: primary lookup fails, secondary succeeds
        String userId = "u2";
        Optional<User> result = findUser("invalid")
                .or(() -> findUser(userId));
        System.out.println("or() result  : " + result.map(User::name).orElse("not found"));
    }

    // --- 8E: stream() — bridges Optional into Stream (Java 9) ---
    static void optionalStream() {
        System.out.println("\n--- 8E: Optional.stream() (Java 9) ---");

        List<String> userIds = List.of("u1", "unknown", "u2", "missing", "u1");

        // Before Java 9, you had to filter and map separately
        // Now: flatMap Optional::stream collapses empty Optionals automatically
        List<User> found = userIds.stream()
                .map(id -> findUser(id))          // Stream<Optional<User>>
                .flatMap(Optional::stream)         // Stream<User> (empties removed)
                .distinct()
                .toList();

        System.out.println("Found users: " + found.stream().map(User::name).toList());

        // Equivalent with Stream.of + filter (old approach)
        List<User> oldWay = userIds.stream()
                .map(id -> findUser(id))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .toList();
        System.out.println("Old way     : " + oldWay.stream().map(User::name).toList());
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 8: Optional Enhancements");
        System.out.println("=".repeat(60));

        basicOperations();
        ifPresentOrElse();
        transformations();
        orMethod();
        optionalStream();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  isEmpty() (Java 11)              -> complement to isPresent()");
        System.out.println("  ifPresentOrElse(fn, emptyFn)     -> handles both branches");
        System.out.println("  or(() -> Optional.of(fallback))  -> chain fallback Optionals");
        System.out.println("  optional.stream()                -> bridges into Stream pipeline");
        System.out.println("  flatMap(Optional::stream)        -> elegant null-safe mapping");
        System.out.println("=".repeat(60));
    }
}
