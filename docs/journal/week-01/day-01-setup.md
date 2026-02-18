# Day 1: Project Setup and Java 21 Modern Features Overview

**Date:** 2025-01-18
**Time Spent:** 3 hours
**Focus:** Repository setup, understanding modern Java feature landscape (Java 9–21)

---

## Goals for Today
- [x] Create repository structure
- [x] Set up build process (no external tools — plain javac)
- [x] Write first feature demo: Records
- [x] Verify all 10 demos compile and run on Java 21 LTS

---

## What I Learned

### Java version landscape
Java releases moved to a 6-month cadence in 2017. LTS versions (8, 11, 17, 21) are the ones used in production.
Java 21 is the current LTS. It includes features from Java 9 through Java 21.

### Key categories of modern Java features

**Language features (syntax changes):**
- Records (16) — immutable data classes
- Sealed classes/interfaces (17) — closed type hierarchies
- Pattern matching for `instanceof` (16), `switch` (21)
- Text blocks (15) — multi-line string literals

**Runtime / concurrency:**
- Virtual threads / Project Loom (21) — lightweight JVM threads
- Structured concurrency (21) — scope-based concurrent task management
- ScopedValues (21) — immutable thread-local replacement

**API improvements (no syntax change):**
- Stream: `takeWhile`, `dropWhile`, `Stream.iterate(seed, pred, fn)`, `Collectors.teeing`, `.toList()`
- Collections: `List.of`, `Set.of`, `Map.of`, `SequencedCollection` (21)
- Optional: `ifPresentOrElse`, `or()`, `stream()`, `isEmpty()`
- Interfaces: private methods (9), expanded default method patterns

---

## Insights

**Records vs traditional POJOs:** A Java record replaces ~30 lines of boilerplate with one line.
The compact canonical constructor allows validation without repeating field names.

**Sealed classes + pattern matching = algebraic data types:** This combination lets you model
closed domains (like an AST or a payment type) the way functional languages do. The compiler
enforces exhaustiveness.

**Virtual threads are not async/await:** They look like regular threads but they don't block
an OS thread when waiting on I/O. This is the key difference from platform threads — you get
simple blocking code with the throughput of async, without the callback complexity.

---

## Build Setup

Chose plain `javac` over Maven/Gradle to keep the focus on the language, not tooling.
The `--enable-preview` flag is needed for `ScopedValue` which is a preview feature in Java 21.

```bash
# Compile all sources
find src -name "*.java" | xargs javac --release 21 --enable-preview -d out

# Run
java --enable-preview -cp out Main records
```

---

## Challenges Faced

- Inner records extending a sealed abstract class: Java doesn't allow non-static inner records
  to `extend` an inner abstract class. Fixed by changing the sealed `Payment` hierarchy to
  use a `sealed interface` instead of `sealed abstract class`, making the records implement it.

- `ScopedValue.callWhere` throws a checked `Exception`. The method signature requires `throws Exception`
  or a try/catch. Wrapped in try/catch to keep the demo method signature clean.

- `List.of(...)` with a `null` element throws `NullPointerException` at construction time.
  Used `new ArrayList<>(Arrays.asList(...))` where nulls are intentional test data.

---

## Tomorrow's Plan
- Day 2: Dive deeper into pattern matching — nested patterns, deconstructing records in switch
- Write a concept guide on how sealed + patterns enable exhaustive type dispatch
- Explore `SequencedCollection` more — useful replacement for LinkedHashMap idioms

---

## Wins of the Day
- All 10 feature demos compiling and running clean on Java 21
- Virtual threads demo shows real ~5x throughput improvement vs fixed thread pool
- Structured concurrency (StructuredTaskScope) works elegantly for fan-out + join patterns
