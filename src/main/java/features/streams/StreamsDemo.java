package features.streams;

import java.util.*;
import java.util.stream.*;
import java.util.function.*;

/**
 * Feature 6: Stream API Enhancements (Java 9-21)
 *
 * Covers modern additions to the Stream API:
 * - takeWhile / dropWhile (Java 9)
 * - Stream.iterate with predicate (Java 9)
 * - Stream.ofNullable (Java 9)
 * - Collectors.teeing (Java 12)
 * - Stream.toList() (Java 16)
 * - Gatherers (Java 22 preview — shown conceptually)
 */
public class StreamsDemo {

    record Employee(String name, String department, double salary) {}

    static List<Employee> employees() {
        return List.of(
            new Employee("Alice",   "Engineering", 95_000),
            new Employee("Bob",     "Engineering", 82_000),
            new Employee("Carol",   "Marketing",   71_000),
            new Employee("Dave",    "Marketing",   68_000),
            new Employee("Eve",     "Engineering", 110_000),
            new Employee("Frank",   "HR",          58_000),
            new Employee("Grace",   "HR",          62_000),
            new Employee("Heidi",   "Marketing",   75_000)
        );
    }

    // --- 6A: takeWhile / dropWhile (Java 9) ---
    static void takeWhileDropWhile() {
        System.out.println("\n--- 6A: takeWhile / dropWhile ---");

        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // takeWhile: takes elements as long as predicate is true, stops on first false
        List<Integer> taken = numbers.stream()
                .takeWhile(n -> n <= 5)
                .toList(); // Java 16 — no need for .collect(Collectors.toList())
        System.out.println("takeWhile(<=5) : " + taken);

        // dropWhile: drops elements while predicate is true, keeps the rest
        List<Integer> dropped = numbers.stream()
                .dropWhile(n -> n <= 5)
                .toList();
        System.out.println("dropWhile(<=5) : " + dropped);

        // Useful for ordered/sorted data
        List<String> words = List.of("apple", "banana", "cherry", "date", "elderberry");
        List<String> afterC = words.stream()
                .dropWhile(w -> w.compareTo("cherry") < 0)
                .toList();
        System.out.println("dropWhile(<cherry): " + afterC);
    }

    // --- 6B: Stream.iterate with predicate and Stream.ofNullable (Java 9) ---
    static void iterateAndNullable() {
        System.out.println("\n--- 6B: Stream.iterate with predicate + Stream.ofNullable ---");

        // Old iterate was infinite; Java 9 adds a stop condition
        List<Integer> powers = Stream.iterate(1, n -> n < 1000, n -> n * 2)
                .toList();
        System.out.println("Powers of 2 < 1000 : " + powers);

        // Fibonacci sequence up to 100
        List<Long> fib = Stream.iterate(new long[]{0, 1}, f -> f[0] < 100, f -> new long[]{f[1], f[0] + f[1]})
                .map(f -> f[0])
                .toList();
        System.out.println("Fibonacci < 100    : " + fib);

        // Stream.ofNullable — avoids null checks before streaming
        String maybeNull = null;
        long count = Stream.ofNullable(maybeNull).count();
        System.out.println("ofNullable(null).count() : " + count); // 0

        String value = "hello";
        List<String> fromNullable = Stream.ofNullable(value).toList();
        System.out.println("ofNullable(\"hello\")     : " + fromNullable);
    }

    // --- 6C: Collectors.teeing (Java 12) ---
    static void teeingCollector() {
        System.out.println("\n--- 6C: Collectors.teeing ---");

        // teeing collects into TWO downstream collectors simultaneously, then merges
        var stats = employees().stream().collect(
            Collectors.teeing(
                Collectors.summingDouble(Employee::salary),          // downstream 1: sum
                Collectors.counting(),                                // downstream 2: count
                (sum, count) -> Map.of("total", sum, "average", sum / count, "count", (double) count)
            )
        );
        System.out.printf("  Count: %.0f | Total: $%.0f | Average: $%.0f%n",
                stats.get("count"), stats.get("total"), stats.get("average"));

        // Find min AND max salary in one pass
        record MinMax(Employee min, Employee max) {}
        MinMax result = employees().stream().collect(
            Collectors.teeing(
                Collectors.minBy(Comparator.comparingDouble(Employee::salary)),
                Collectors.maxBy(Comparator.comparingDouble(Employee::salary)),
                (min, max) -> new MinMax(min.orElseThrow(), max.orElseThrow())
            )
        );
        System.out.printf("  Lowest paid : %s ($%.0f)%n", result.min().name(), result.min().salary());
        System.out.printf("  Highest paid: %s ($%.0f)%n", result.max().name(), result.max().salary());
    }

    // --- 6D: Grouping, Partitioning and Downstream Collectors ---
    static void advancedCollectors() {
        System.out.println("\n--- 6D: Grouping + Downstream Collectors ---");

        // Group by department, then get average salary per department
        Map<String, Double> avgByDept = employees().stream().collect(
            Collectors.groupingBy(
                Employee::department,
                Collectors.averagingDouble(Employee::salary)
            )
        );
        avgByDept.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> System.out.printf("  %-15s avg salary = $%.0f%n", e.getKey(), e.getValue()));

        // Partition into above/below 75k
        System.out.println();
        Map<Boolean, List<Employee>> partitioned = employees().stream().collect(
            Collectors.partitioningBy(e -> e.salary() >= 75_000)
        );
        System.out.println("  >= $75k: " + partitioned.get(true).stream().map(Employee::name).toList());
        System.out.println("  <  $75k: " + partitioned.get(false).stream().map(Employee::name).toList());
    }

    // --- 6E: flatMap, mapMulti (Java 16) ---
    static void flatMapAndMapMulti() {
        System.out.println("\n--- 6E: flatMap vs mapMulti (Java 16) ---");

        List<List<Integer>> nested = List.of(
            List.of(1, 2, 3),
            List.of(4, 5),
            List.of(6, 7, 8, 9)
        );

        // flatMap
        List<Integer> flat = nested.stream()
                .flatMap(Collection::stream)
                .toList();
        System.out.println("flatMap result : " + flat);

        // mapMulti — more efficient when emitting 0 or many elements per input
        // For each even number, emit it and its square
        List<Integer> mapMultiResult = flat.stream()
                .<Integer>mapMulti((n, consumer) -> {
                    if (n % 2 == 0) {
                        consumer.accept(n);
                        consumer.accept(n * n);
                    }
                })
                .toList();
        System.out.println("mapMulti (even + square): " + mapMultiResult);
    }

    // --- 6F: Stream.toList() vs Collectors.toList() ---
    static void streamToList() {
        System.out.println("\n--- 6F: Stream.toList() (Java 16) ---");

        // Stream.toList() returns an unmodifiable list (like List.copyOf)
        List<String> names = employees().stream()
                .map(Employee::name)
                .filter(n -> n.length() > 4)
                .sorted()
                .toList(); // Java 16 — shorter and unmodifiable
        System.out.println("Names (len>4, sorted): " + names);

        try {
            names.add("intruder");
        } catch (UnsupportedOperationException e) {
            System.out.println("toList() is unmodifiable: " + e.getClass().getSimpleName());
        }
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 6: Stream API Enhancements");
        System.out.println("=".repeat(60));

        takeWhileDropWhile();
        iterateAndNullable();
        teeingCollector();
        advancedCollectors();
        flatMapAndMapMulti();
        streamToList();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  takeWhile/dropWhile (Java 9)  -> predicate-based slicing");
        System.out.println("  Stream.iterate(seed, pred, fn) -> bounded iteration");
        System.out.println("  Stream.ofNullable(x)           -> safe single-element stream");
        System.out.println("  Collectors.teeing(d1, d2, fn)  -> two collectors, one pass");
        System.out.println("  mapMulti(fn)                   -> efficient 1-to-many mapping");
        System.out.println("  .toList()                      -> unmodifiable list, Java 16");
        System.out.println("=".repeat(60));
    }
}
