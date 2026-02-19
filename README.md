# Java Mastery — Modern Java Features (Java 17–21)

Structured learning repository covering modern Java features from Java 9 through Java 21 LTS.
Each module is a self-contained, runnable example with inline explanations.

---

## Features Covered

| # | Feature | Java Version | File |
|---|---------|-------------|------|
| 1 | Records | Java 16+ | `features/records/RecordsDemo.java` |
| 2 | Sealed Classes & Interfaces | Java 17+ | `features/sealed/SealedClassesDemo.java` |
| 3 | Pattern Matching (instanceof, switch, deconstruction) | Java 16–21 | `features/patterns/PatternMatchingDemo.java` |
| 4 | Text Blocks | Java 15+ | `features/textblocks/TextBlocksDemo.java` |
| 5 | Virtual Threads & Structured Concurrency (Project Loom) | Java 21 | `features/virtualthreads/VirtualThreadsDemo.java` |
| 6 | Stream API Enhancements | Java 9–16 | `features/streams/StreamsDemo.java` |
| 7 | Collections API Enhancements | Java 9–21 | `features/collections/CollectionsDemo.java` |
| 8 | Optional Enhancements | Java 9–11 | `features/optional/OptionalDemo.java` |
| 9 | Interface Enhancements & Functional Patterns | Java 8–21 | `features/interfaces/InterfaceEnhancementsDemo.java` |
| 10 | Exception Handling | Java 7–21 | `features/exceptions/ExceptionsDemo.java` |
| **11** | **Java Platform Module System (JPMS)** | **Java 9+** | **`modules/` — multi-module project** |

---

## JPMS Multi-Module Demo

A complete **5-module payment processing system** demonstrating:
- Service Provider Interface (SPI) pattern with `uses` / `provides`
- Strong encapsulation — non-exported packages are invisible
- `requires`, `exports`, `requires transitive` directives
- ServiceLoader-based plugin discovery
- True separation of API and implementation

**Run it:**
```bash
bash compile_modules.sh
```

**[Full JPMS documentation →](docs/modules/MODULES-README.md)**

---

## Requirements

- **Java 21 LTS** (OpenJDK or Oracle JDK)
- No external dependencies — standard library only

Verify your installation:
```bash
java -version
# java version "21.0.x" 2024-xx-xx LTS
```

---

## Running the Examples

### Compile and run all features:
```bash
bash compile_and_run.sh
```

### Run a single feature:
```bash
bash compile_and_run.sh records
bash compile_and_run.sh sealed
bash compile_and_run.sh patterns
bash compile_and_run.sh textblocks
bash compile_and_run.sh threads
bash compile_and_run.sh streams
bash compile_and_run.sh collections
bash compile_and_run.sh optional
bash compile_and_run.sh interfaces
bash compile_and_run.sh exceptions
```

### Manual compilation:
```bash
mkdir -p out
find src -name "*.java" | xargs javac --release 21 --enable-preview -d out
java --enable-preview -cp out Main
```

---

## Repository Structure

```
java-mastery/
├── src/main/java/
│   ├── Main.java                          # Central runner with feature selector
│   └── features/
│       ├── records/          RecordsDemo.java
│       ├── sealed/           SealedClassesDemo.java
│       ├── patterns/         PatternMatchingDemo.java
│       ├── textblocks/       TextBlocksDemo.java
│       ├── virtualthreads/   VirtualThreadsDemo.java
│       ├── streams/          StreamsDemo.java
│       ├── collections/      CollectionsDemo.java
│       ├── optional/         OptionalDemo.java
│       ├── interfaces/       InterfaceEnhancementsDemo.java
│       └── exceptions/       ExceptionsDemo.java
├── docs/
│   ├── journal/              Daily learning notes
│   └── concepts/             Deep-dive concept guides
├── resources/                Reference materials
├── compile_and_run.sh        Build + run script
├── .gitignore
└── README.md
```

---

## Feature Highlights

### Records (Java 16)
Immutable data carriers with auto-generated constructor, accessors, `equals`, `hashCode`, `toString`.
Compact canonical constructors enable concise validation.

```java
record Person(String name, int age) {
    Person { if (age < 0) throw new IllegalArgumentException(); }
    String greeting() { return "Hello, " + name; }
}
```

### Sealed Classes (Java 17)
Restrict class hierarchies to a known set of subtypes. Enables exhaustive `switch` without a `default`.

```java
sealed interface Shape permits Circle, Rectangle, Triangle {}
double area = switch (shape) {
    case Circle c    -> Math.PI * c.radius() * c.radius();
    case Rectangle r -> r.width() * r.height();
    case Triangle t  -> 0.5 * t.base() * t.height();
};
```

### Pattern Matching (Java 16–21)
Type-safe binding in `instanceof` and `switch`, with guards and record deconstruction.

```java
// instanceof with binding variable
if (obj instanceof String s && s.length() > 3) { ... }

// switch with type patterns and guards
String result = switch (val) {
    case Integer i when i < 0 -> "Negative";
    case Integer i            -> "Positive: " + i;
    case String s             -> "String: " + s;
    default                   -> "Other";
};

// Record deconstruction
case Point(var x, var y) when x == 0 -> "On Y-axis";
```

### Virtual Threads (Java 21)
Lightweight JVM-managed threads that scale to millions. Ideal for I/O-bound workloads.

```java
// One virtual thread per task — no pool sizing needed
try (var exec = Executors.newVirtualThreadPerTaskExecutor()) {
    for (int i = 0; i < 100_000; i++) {
        exec.submit(() -> callExternalService());
    }
}

// Structured concurrency
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    var user   = scope.fork(() -> fetchUser(id));
    var orders = scope.fork(() -> fetchOrders(id));
    scope.join().throwIfFailed();
    process(user.get(), orders.get());
}
```

### Text Blocks (Java 15)
Multi-line strings with automatic indentation stripping.

```java
String json = """
        {
            "name": "%s",
            "age": %d
        }
        """.formatted(name, age);
```

### Stream Enhancements (Java 9–16)
```java
// takeWhile / dropWhile
stream.takeWhile(n -> n < 10)

// Collectors.teeing — two collectors in one pass
Collectors.teeing(Collectors.counting(), Collectors.summingDouble(...), (count, sum) -> ...)

// Stream.toList() — unmodifiable, Java 16
list.stream().filter(...).toList()
```

---

## Learning Path

**Week 1 — Language Features**
- Records, Sealed Classes, Pattern Matching, Text Blocks

**Week 2 — Concurrency & Runtime**
- Virtual Threads, Structured Concurrency, ScopedValues

**Week 3 — API Improvements**
- Stream enhancements, Collections API, Optional, Interface patterns

**Week 4 — Applied Practice**
- Combine features in real-world mini-projects
- REST API with virtual threads
- Expression evaluator with sealed + pattern matching
- Data pipeline with records + streams

---

## Related Learning

Part of a broader learning journey:
- [langchain-mastery](https://github.com/ashutoshdwivedi16/langchain-mastery) — LangChain and LLM application development
