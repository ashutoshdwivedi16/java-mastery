package features.virtualthreads;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * Feature 5: Virtual Threads / Project Loom (Java 21)
 *
 * Virtual threads are lightweight threads managed by the JVM, not the OS.
 * They enable high-concurrency I/O-bound workloads without thread pool tuning.
 * - Platform threads: ~1 MB stack, OS-managed, limited to thousands
 * - Virtual threads: ~few KB, JVM-managed, can scale to millions
 */
public class VirtualThreadsDemo {

    // Simulate I/O latency (network call, DB query, etc.)
    static void simulateIO(String task, int millis) {
        try { Thread.sleep(millis); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    // --- 5A: Creating Virtual Threads ---
    static void creatingVirtualThreads() throws InterruptedException {
        System.out.println("\n--- 5A: Creating Virtual Threads ---");

        // Method 1: Thread.ofVirtual()
        Thread vt1 = Thread.ofVirtual()
                .name("vt-worker-1")
                .start(() -> {
                    System.out.println("  Running on: " + Thread.currentThread() +
                            " | virtual=" + Thread.currentThread().isVirtual());
                });

        // Method 2: Thread.startVirtualThread()  (shorthand)
        Thread vt2 = Thread.startVirtualThread(() ->
                System.out.println("  startVirtualThread() | virtual=" + Thread.currentThread().isVirtual()));

        // Method 3: via ExecutorService
        try (ExecutorService exec = Executors.newVirtualThreadPerTaskExecutor()) {
            exec.submit(() -> System.out.println("  Via executor | virtual=" + Thread.currentThread().isVirtual()));
        }

        vt1.join();
        vt2.join();
    }

    // --- 5B: Virtual vs Platform thread throughput ---
    static void throughputComparison() throws InterruptedException {
        System.out.println("\n--- 5B: Throughput Comparison ---");

        int taskCount = 1000;
        int ioDelayMs = 10; // Simulate a 10ms I/O operation per task

        // Platform threads (fixed pool)
        int poolSize = Math.min(200, taskCount);
        Instant startPlatform = Instant.now();
        try (ExecutorService platform = Executors.newFixedThreadPool(poolSize)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < taskCount; i++) {
                final int id = i;
                futures.add(platform.submit(() -> simulateIO("platform-" + id, ioDelayMs)));
            }
            for (Future<?> f : futures) {
                try { f.get(); } catch (ExecutionException ignored) {}
            }
        }
        long platformMs = Duration.between(startPlatform, Instant.now()).toMillis();

        // Virtual threads (one per task — no pool sizing needed)
        Instant startVirtual = Instant.now();
        try (ExecutorService virtual = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < taskCount; i++) {
                final int id = i;
                futures.add(virtual.submit(() -> simulateIO("virtual-" + id, ioDelayMs)));
            }
            for (Future<?> f : futures) {
                try { f.get(); } catch (ExecutionException ignored) {}
            }
        }
        long virtualMs = Duration.between(startVirtual, Instant.now()).toMillis();

        System.out.printf("  Tasks: %,d | I/O delay: %dms each%n", taskCount, ioDelayMs);
        System.out.printf("  Platform threads (pool=%d) : %,d ms%n", poolSize, platformMs);
        System.out.printf("  Virtual threads (unlimited): %,d ms%n", virtualMs);
        System.out.printf("  Speedup: %.1fx%n", (double) platformMs / virtualMs);
    }

    // --- 5C: Structured Concurrency (Java 21 preview → 21 standard) ---
    static void structuredConcurrency() throws InterruptedException, ExecutionException {
        System.out.println("\n--- 5C: Structured Concurrency ---");

        // StructuredTaskScope ensures all subtasks finish before scope exits
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            // Fork concurrent tasks
            StructuredTaskScope.Subtask<String> userTask = scope.fork(() -> {
                simulateIO("fetchUser", 50);
                return "Alice (age 30)";
            });

            StructuredTaskScope.Subtask<String> ordersTask = scope.fork(() -> {
                simulateIO("fetchOrders", 80);
                return "3 orders: [#101, #102, #103]";
            });

            StructuredTaskScope.Subtask<String> recTask = scope.fork(() -> {
                simulateIO("fetchRecommendations", 60);
                return "Recommended: Java 21 book";
            });

            // Wait for ALL subtasks to complete (or any to fail)
            scope.join().throwIfFailed();

            // All results available here
            System.out.println("  User         : " + userTask.get());
            System.out.println("  Orders       : " + ordersTask.get());
            System.out.println("  Recommended  : " + recTask.get());
        }
    }

    // --- 5D: Thread-local variables with virtual threads ---
    static void threadLocalDemo() throws InterruptedException {
        System.out.println("\n--- 5D: Thread-Local Variables ---");

        ThreadLocal<String> requestId = new ThreadLocal<>();

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            final String id = "REQ-" + i;
            Thread t = Thread.ofVirtual().start(() -> {
                requestId.set(id);
                simulateIO("process", 10);
                // Each virtual thread has its own ThreadLocal copy
                System.out.println("  Thread " + Thread.currentThread().getName() +
                        " | requestId=" + requestId.get());
                requestId.remove(); // always clean up
            });
            threads.add(t);
        }
        for (Thread t : threads) t.join();
    }

    // --- 5E: ScopedValues (Java 21) — preferred over ThreadLocal for virtual threads ---
    static void scopedValuesDemo() throws InterruptedException, ExecutionException {
        System.out.println("\n--- 5E: ScopedValues (Java 21) ---");

        // ScopedValues are immutable bindings visible within a scope
        ScopedValue<String> USER_CONTEXT = ScopedValue.newInstance();
        ScopedValue<Integer> REQUEST_ID  = ScopedValue.newInstance();

        try {
            ScopedValue.callWhere(USER_CONTEXT, "alice@example.com",
                () -> ScopedValue.callWhere(REQUEST_ID, 42, () -> {
                    System.out.println("  User       : " + USER_CONTEXT.get());
                    System.out.println("  Request ID : " + REQUEST_ID.get());

                    // Nested scope inherits parent values automatically
                    ScopedValue.runWhere(USER_CONTEXT, "overridden@example.com", () ->
                        System.out.println("  Nested user: " + USER_CONTEXT.get())
                    );

                    // Parent scope still sees original value
                    System.out.println("  After nest : " + USER_CONTEXT.get());
                    return null;
                })
            );
        } catch (Exception e) {
            System.out.println("  ScopedValue error: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=".repeat(60));
        System.out.println("Feature 5: Virtual Threads (Project Loom)");
        System.out.println("=".repeat(60));

        creatingVirtualThreads();
        throughputComparison();
        structuredConcurrency();
        threadLocalDemo();
        scopedValuesDemo();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  Thread.ofVirtual().start(...)         -> create a virtual thread");
        System.out.println("  Executors.newVirtualThreadPerTaskExecutor() -> one vt per task");
        System.out.println("  Virtual threads block cheaply on I/O  -> massive throughput gain");
        System.out.println("  StructuredTaskScope                   -> structured concurrency");
        System.out.println("  ScopedValue                           -> safe alternative to ThreadLocal");
        System.out.println("=".repeat(60));
    }
}
