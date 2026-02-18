package features.interfaces;

import java.util.Comparator;
import java.util.List;
import java.util.function.*;

/**
 * Feature 9: Interface Enhancements (Java 8-21)
 *
 * Covers:
 * - Default methods (Java 8)
 * - Static methods in interfaces (Java 8)
 * - Private methods in interfaces (Java 9)
 * - Functional interfaces and method references
 * - Composing functions
 */
public class InterfaceEnhancementsDemo {

    // --- 9A: Default and Static methods ---
    interface Validator<T> {
        boolean validate(T value);

        // Default method — adds behaviour without breaking existing implementations
        default Validator<T> and(Validator<T> other) {
            return value -> this.validate(value) && other.validate(value);
        }

        default Validator<T> or(Validator<T> other) {
            return value -> this.validate(value) || other.validate(value);
        }

        default Validator<T> negate() {
            return value -> !this.validate(value);
        }

        // Static factory method
        static <T> Validator<T> of(Validator<T> v) {
            return v;
        }
    }

    // --- 9B: Private methods in interfaces (Java 9) ---
    interface Logger {
        void log(String message);

        default void info(String msg)    { log(formatMessage("INFO",  msg)); }
        default void warning(String msg) { log(formatMessage("WARN",  msg)); }
        default void error(String msg)   { log(formatMessage("ERROR", msg)); }

        // Private method — shared logic, not part of public API
        private String formatMessage(String level, String msg) {
            return "[" + level + "] " + msg;
        }
    }

    // --- 9C: Sealed interface hierarchy example ---
    sealed interface Result<T> permits Success, Failure {
        boolean isSuccess();
        T getOrElse(T defaultValue);
    }

    record Success<T>(T value) implements Result<T> {
        @Override public boolean isSuccess() { return true; }
        @Override public T getOrElse(T def) { return value; }
    }

    record Failure<T>(String reason) implements Result<T> {
        @Override public boolean isSuccess() { return false; }
        @Override public T getOrElse(T def) { return def; }
    }

    static Result<Integer> divide(int a, int b) {
        if (b == 0) return new Failure<>("Division by zero");
        return new Success<>(a / b);
    }

    // --- 9D: Functional Interface composition ---
    static void functionalComposition() {
        System.out.println("\n--- 9D: Functional Interface Composition ---");

        // Function composition: andThen, compose
        Function<Integer, Integer> times2  = x -> x * 2;
        Function<Integer, Integer> plus10  = x -> x + 10;
        Function<Integer, String>  toStr   = x -> "Result: " + x;

        // andThen: times2 first, then plus10, then toStr
        Function<Integer, String> pipeline = times2.andThen(plus10).andThen(toStr);
        System.out.println("Pipeline(5) : " + pipeline.apply(5)); // (5*2)+10 = 20

        // compose: runs right-to-left (plus10 first, then times2)
        Function<Integer, Integer> composed = times2.compose(plus10);
        System.out.println("Composed(5) : " + composed.apply(5)); // (5+10)*2 = 30

        // Predicate composition
        Predicate<String> notEmpty = s -> !s.isEmpty();
        Predicate<String> longerThan3 = s -> s.length() > 3;
        Predicate<String> startsWithA = s -> s.startsWith("A");

        Predicate<String> combined = notEmpty.and(longerThan3).and(startsWithA);

        List<String> words = List.of("", "Alice", "Al", "Ann", "Bob", "Andrew", "Abc");
        List<String> filtered = words.stream().filter(combined).toList();
        System.out.println("Filtered    : " + filtered);

        // Consumer chaining: andThen
        Consumer<String> print  = s -> System.out.print("  print: " + s);
        Consumer<String> upper  = s -> System.out.println("  upper: " + s.toUpperCase());
        Consumer<String> both   = print.andThen(upper);
        System.out.println("Consumer chaining:");
        both.accept("hello");
    }

    // --- 9E: Method References ---
    static void methodReferences() {
        System.out.println("\n--- 9E: Method References ---");

        List<String> names = List.of("Alice", "Bob", "Charlie", "Dave");

        // Static method reference
        List<Integer> lengths = names.stream()
                .map(String::length)   // instance method reference on the parameter
                .toList();
        System.out.println("Lengths           : " + lengths);

        // Bound instance method reference (specific instance)
        String prefix = "Hello, ";
        Function<String, String> greet = prefix::concat;
        List<String> greetings = names.stream().map(greet).toList();
        System.out.println("Greetings         : " + greetings);

        // Constructor reference
        Function<String, StringBuilder> sbFactory = StringBuilder::new;
        StringBuilder sb = sbFactory.apply("initial content");
        System.out.println("Constructor ref   : " + sb);

        // Unbound method reference (method on type, first arg is receiver)
        Comparator<String> byLength   = Comparator.comparingInt(String::length);
        Comparator<String> alphabetic = Comparator.naturalOrder();
        List<String> sorted = names.stream()
                .sorted(byLength.thenComparing(alphabetic))
                .toList();
        System.out.println("Sorted by length  : " + sorted);
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 9: Interface Enhancements");
        System.out.println("=".repeat(60));

        // 9A: Validator with default methods
        System.out.println("\n--- 9A: Default Methods — Composable Validator ---");
        Validator<String> notEmpty   = s -> !s.isBlank();
        Validator<String> minLength  = s -> s.length() >= 3;
        Validator<String> noSpaces   = s -> !s.contains(" ");

        Validator<String> usernameValidator = notEmpty.and(minLength).and(noSpaces);

        String[] usernames = {"", "ab", "alice", "alice jones", "admin"};
        for (String u : usernames) {
            System.out.printf("  %-15s valid=%b%n", "\"" + u + "\"", usernameValidator.validate(u));
        }

        // 9B: Logger with private interface method
        System.out.println("\n--- 9B: Private Interface Methods (Java 9) ---");
        Logger console = message -> System.out.println("  " + message);
        console.info("Application started");
        console.warning("Disk space low");
        console.error("Connection timeout");

        // 9C: Sealed Result type
        System.out.println("\n--- 9C: Sealed Result Type ---");
        int[][] pairs = {{10, 2}, {7, 0}, {15, 3}, {8, 0}};
        for (int[] pair : pairs) {
            Result<Integer> result = divide(pair[0], pair[1]);
            if (result instanceof Success<Integer> s) {
                System.out.printf("  %d / %d = %d%n", pair[0], pair[1], s.value());
            } else if (result instanceof Failure<Integer> f) {
                System.out.printf("  %d / %d -> Error: %s%n", pair[0], pair[1], f.reason());
            }
        }

        functionalComposition();
        methodReferences();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  default methods     -> extend interface without breaking impls");
        System.out.println("  private methods     -> shared logic inside interface (Java 9)");
        System.out.println("  static methods      -> factory/utility on the interface itself");
        System.out.println("  Function.andThen()  -> left-to-right function composition");
        System.out.println("  Predicate.and/or()  -> combine predicates cleanly");
        System.out.println("=".repeat(60));
    }
}
