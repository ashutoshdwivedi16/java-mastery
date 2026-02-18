package features.exceptions;

import java.io.*;
import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * Feature 10: Modern Exception Handling and Try-with-Resources
 *
 * Covers:
 * - try-with-resources (Java 7+) — proper resource management
 * - Multi-catch (Java 7+) — catch multiple exception types
 * - Effectively final variables in catch (Java 9)
 * - AutoCloseable and custom resources
 * - Exception chaining and suppressed exceptions
 */
public class ExceptionsDemo {

    // --- 10A: try-with-resources ---
    static class DatabaseConnection implements AutoCloseable {
        private final String url;
        private boolean open;

        DatabaseConnection(String url) {
            this.url = url;
            this.open = true;
            System.out.println("  [DB] Opened connection to " + url);
        }

        void query(String sql) {
            if (!open) throw new IllegalStateException("Connection is closed");
            System.out.println("  [DB] Executing: " + sql);
        }

        @Override
        public void close() {
            open = false;
            System.out.println("  [DB] Closed connection to " + url);
        }
    }

    static class FileProcessor implements AutoCloseable {
        private final String filename;

        FileProcessor(String filename) {
            this.filename = filename;
            System.out.println("  [File] Opened " + filename);
        }

        void process() { System.out.println("  [File] Processing " + filename); }

        @Override
        public void close() { System.out.println("  [File] Closed " + filename); }
    }

    static void tryWithResources() {
        System.out.println("\n--- 10A: try-with-resources ---");

        // Resources closed automatically in reverse order of declaration
        try (DatabaseConnection db  = new DatabaseConnection("jdbc:postgresql://localhost/mydb");
             FileProcessor      fp  = new FileProcessor("output.csv")) {
            db.query("SELECT * FROM users LIMIT 10");
            fp.process();
        } // db.close() and fp.close() called automatically here, even on exception
        System.out.println("  Both resources closed cleanly");
    }

    // --- 10B: Effectively final variable in catch (Java 9) ---
    static void effectivelyFinalCatch() {
        System.out.println("\n--- 10B: Effectively Final in catch (Java 9) ---");

        // Before Java 9: had to re-declare a final variable inside catch
        // Java 9+: can use effectively-final variable from outer scope in catch
        Exception cause = new Exception("root cause");
        try {
            throw new RuntimeException("wrapper", cause);
        } catch (Exception e) {
            // 'e' is effectively final here — can be used in lambdas/inner classes
            System.out.println("  Caught: " + e.getMessage());
            System.out.println("  Cause : " + e.getCause().getMessage());
        }
    }

    // --- 10C: Multi-catch ---
    static void multiCatch() {
        System.out.println("\n--- 10C: Multi-catch ---");

        // Note: List.of does not allow nulls; use Arrays.asList for null-containing lists
        List<String> inputs = new java.util.ArrayList<>(java.util.Arrays.asList("42", "not-a-number", null, "100"));

        for (String input : inputs) {
            try {
                int value = Integer.parseInt(input);       // NumberFormatException
                if (value > 50) throw new IOException("Value too large: " + value);
                System.out.println("  OK: " + value);
            } catch (NumberFormatException | NullPointerException e) {
                // Multi-catch: same handler for related exception types
                System.out.println("  Parse error [" + e.getClass().getSimpleName() + "]: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("  IO error: " + e.getMessage());
            }
        }
    }

    // --- 10D: Suppressed exceptions ---
    static class BrokenResource implements AutoCloseable {
        @Override
        public void close() throws Exception {
            throw new Exception("close() failed!");
        }
    }

    static void suppressedExceptions() {
        System.out.println("\n--- 10D: Suppressed Exceptions ---");

        // When both the body throws AND close() throws,
        // the body exception is primary; close() exception is suppressed
        try {
            try (BrokenResource r = new BrokenResource()) {
                throw new RuntimeException("Body exception");
            }
        } catch (Exception primary) {
            System.out.println("  Primary    : " + primary.getMessage());
            for (Throwable suppressed : primary.getSuppressed()) {
                System.out.println("  Suppressed : " + suppressed.getMessage());
            }
        }
    }

    // --- 10E: Exception wrapping / chaining ---
    static class ServiceException extends RuntimeException {
        private final String errorCode;

        ServiceException(String errorCode, String message, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
        }

        String errorCode() { return errorCode; }
    }

    static int parseConfig(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            // Wrap lower-level exception in a domain exception
            throw new ServiceException("CONFIG_PARSE_ERROR",
                    "Failed to parse config value: '" + value + "'", e);
        }
    }

    static void exceptionChaining() {
        System.out.println("\n--- 10E: Exception Chaining ---");

        String[] configs = {"8080", "invalid-port", "443"};

        for (String cfg : configs) {
            try {
                int port = parseConfig(cfg);
                System.out.println("  Port: " + port);
            } catch (ServiceException e) {
                System.out.println("  ServiceException [" + e.errorCode() + "]: " + e.getMessage());
                System.out.println("  Root cause: " + e.getCause().getClass().getSimpleName());
            }
        }
    }

    // --- 10F: Optional as an alternative to checked exceptions ---
    static Optional<Integer> safeParse(String value) {
        try {
            return Optional.of(Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    static void optionalVsException() {
        System.out.println("\n--- 10F: Optional as Exception Alternative ---");

        List<String> inputs = List.of("10", "twenty", "30", "forty", "50");
        int sum = inputs.stream()
                .map(ExceptionsDemo::safeParse)
                .filter(Optional::isPresent)
                .mapToInt(Optional::get)
                .sum();
        System.out.println("  Inputs : " + inputs);
        System.out.println("  Sum (parseable only): " + sum);
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 10: Exception Handling");
        System.out.println("=".repeat(60));

        tryWithResources();
        effectivelyFinalCatch();
        multiCatch();
        suppressedExceptions();
        exceptionChaining();
        optionalVsException();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  try-with-resources      -> AutoCloseable, reverse-order close");
        System.out.println("  catch (A | B e)         -> single handler for multiple types");
        System.out.println("  getSuppressed()         -> exceptions from close() preserved");
        System.out.println("  throw new X(msg, cause) -> always chain the root cause");
        System.out.println("  Optional<T>             -> cleaner than checked exceptions for parsing");
        System.out.println("=".repeat(60));
    }
}
