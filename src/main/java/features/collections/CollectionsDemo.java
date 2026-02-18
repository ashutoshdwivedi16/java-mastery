package features.collections;

import java.util.*;
import java.util.stream.*;

/**
 * Feature 7: Collections API Enhancements (Java 9-21)
 *
 * Covers:
 * - Collection factory methods: List.of, Set.of, Map.of (Java 9)
 * - Map.copyOf, List.copyOf (Java 10)
 * - SequencedCollection, SequencedMap, SequencedSet (Java 21)
 * - Map.getOrDefault, merge, computeIfAbsent patterns
 */
public class CollectionsDemo {

    // --- 7A: Immutable collection factory methods (Java 9) ---
    static void factoryMethods() {
        System.out.println("\n--- 7A: Immutable Collection Factory Methods (Java 9) ---");

        // List.of — immutable, no nulls allowed
        List<String> languages = List.of("Java", "Python", "Kotlin", "Scala");
        System.out.println("List.of     : " + languages);

        // Set.of — immutable, no duplicates, no nulls, unordered
        Set<Integer> primes = Set.of(2, 3, 5, 7, 11, 13);
        System.out.println("Set.of      : " + primes + " (order varies)");

        // Map.of — up to 10 key-value pairs inline
        Map<String, Integer> scores = Map.of(
                "Alice", 95,
                "Bob",   87,
                "Carol", 92
        );
        System.out.println("Map.of      : " + new TreeMap<>(scores)); // sorted for display

        // Map.ofEntries — no 10-pair limit
        Map<String, String> capitals = Map.ofEntries(
                Map.entry("France", "Paris"),
                Map.entry("Germany", "Berlin"),
                Map.entry("Japan", "Tokyo"),
                Map.entry("Brazil", "Brasilia")
        );
        System.out.println("Map.ofEntries: " + new TreeMap<>(capitals));

        // Immutability check
        try {
            languages.add("Rust");
        } catch (UnsupportedOperationException e) {
            System.out.println("List.of is immutable: " + e.getClass().getSimpleName());
        }
    }

    // --- 7B: Defensive copies — copyOf (Java 10) ---
    static void copyOfMethods() {
        System.out.println("\n--- 7B: copyOf for Defensive Copies (Java 10) ---");

        List<String> mutable = new ArrayList<>(List.of("a", "b", "c"));
        List<String> immutableCopy = List.copyOf(mutable);

        mutable.add("d"); // modifying original
        System.out.println("Original (after add) : " + mutable);
        System.out.println("Immutable copy       : " + immutableCopy); // unchanged

        Map<String, Integer> mutableMap = new HashMap<>(Map.of("x", 1, "y", 2));
        Map<String, Integer> immutableMap = Map.copyOf(mutableMap);
        mutableMap.put("z", 3);
        System.out.println("Original map (after put): " + new TreeMap<>(mutableMap));
        System.out.println("Immutable copy          : " + new TreeMap<>(immutableMap));
    }

    // --- 7C: SequencedCollection (Java 21) ---
    static void sequencedCollections() {
        System.out.println("\n--- 7C: SequencedCollection / SequencedMap (Java 21) ---");

        // SequencedCollection interface: getFirst(), getLast(), reversed()
        // All List implementations now implement SequencedCollection
        List<String> items = new ArrayList<>(List.of("alpha", "beta", "gamma", "delta"));

        System.out.println("List            : " + items);
        System.out.println("getFirst()      : " + items.getFirst());
        System.out.println("getLast()       : " + items.getLast());
        System.out.println("reversed()      : " + items.reversed());

        // addFirst / addLast (also SequencedCollection methods)
        items.addFirst("zeta");
        items.addLast("omega");
        System.out.println("After addFirst/Last: " + items);
        System.out.println("removeFirst()   : " + items.removeFirst() + " | remaining: " + items);

        // SequencedMap — LinkedHashMap now exposes firstEntry(), lastEntry()
        System.out.println();
        SequencedMap<String, Integer> seqMap = new LinkedHashMap<>();
        seqMap.put("one",   1);
        seqMap.put("two",   2);
        seqMap.put("three", 3);
        seqMap.put("four",  4);

        System.out.println("SequencedMap    : " + seqMap);
        System.out.println("firstEntry()    : " + seqMap.firstEntry());
        System.out.println("lastEntry()     : " + seqMap.lastEntry());
        System.out.println("reversed()      : " + seqMap.reversed());

        // SequencedSet — LinkedHashSet
        SequencedSet<String> seqSet = new LinkedHashSet<>(List.of("x", "y", "z"));
        System.out.println("\nSequencedSet    : " + seqSet);
        System.out.println("getFirst()      : " + seqSet.getFirst());
        System.out.println("getLast()       : " + seqSet.getLast());
    }

    // --- 7D: Map utility methods ---
    static void mapUtilities() {
        System.out.println("\n--- 7D: Map Utility Methods ---");

        // getOrDefault
        Map<String, Integer> wordCount = new HashMap<>();
        String[] words = {"java", "python", "java", "rust", "java", "python"};
        for (String word : words) {
            wordCount.merge(word, 1, Integer::sum); // merge: insert 1 or sum existing
        }
        System.out.println("Word counts (via merge): " + new TreeMap<>(wordCount));

        // computeIfAbsent — initialize lazily
        Map<String, List<String>> groups = new HashMap<>();
        String[][] assignments = {{"Alice", "Engineering"}, {"Bob", "Marketing"},
                {"Carol", "Engineering"}, {"Dave", "Marketing"}, {"Eve", "HR"}};
        for (String[] a : assignments) {
            groups.computeIfAbsent(a[1], k -> new ArrayList<>()).add(a[0]);
        }
        System.out.println("Groups (computeIfAbsent): " + new TreeMap<>(groups));

        // putIfAbsent — only insert if key absent
        Map<String, String> config = new HashMap<>(Map.of("host", "localhost"));
        config.putIfAbsent("host", "example.com"); // won't overwrite
        config.putIfAbsent("port", "8080");         // will insert
        System.out.println("Config (putIfAbsent): " + new TreeMap<>(config));

        // replaceAll — transform all values
        Map<String, Integer> prices = new HashMap<>(Map.of("apple", 100, "banana", 50, "cherry", 200));
        prices.replaceAll((k, v) -> (int)(v * 1.1)); // apply 10% price increase
        System.out.println("Prices after 10% increase: " + new TreeMap<>(prices));
    }

    // --- 7E: Collection -> Stream -> Collection round-trips ---
    static void collectionStreamInterop() {
        System.out.println("\n--- 7E: Collection / Stream Interoperability ---");

        // Collectors.groupingBy produces a regular (mutable) map by default
        List<String> names = List.of("Alice", "Bob", "Charlie", "Anna", "Brian", "Catherine");

        Map<Character, List<String>> byInitial = names.stream()
                .collect(java.util.stream.Collectors.groupingBy(n -> n.charAt(0)));
        System.out.println("By initial: " + new TreeMap<>(byInitial));

        // Convert Map to sorted list of entries
        List<Map.Entry<Character, List<String>>> sorted = byInitial.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();
        System.out.println("Sorted entries: " + sorted);
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 7: Collections API Enhancements");
        System.out.println("=".repeat(60));

        factoryMethods();
        copyOfMethods();
        sequencedCollections();
        mapUtilities();
        collectionStreamInterop();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  List.of / Set.of / Map.of      -> immutable, null-hostile (Java 9)");
        System.out.println("  List.copyOf(collection)        -> defensive immutable copy (Java 10)");
        System.out.println("  SequencedCollection            -> getFirst/Last/reversed (Java 21)");
        System.out.println("  merge(k, v, fn)                -> clean word-count pattern");
        System.out.println("  computeIfAbsent(k, fn)         -> lazy initialisation in maps");
        System.out.println("=".repeat(60));
    }
}
