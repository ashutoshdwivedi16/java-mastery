# Java Module System — Senior Architect Interview Questions

Complete list of 35 questions organized by category. Questions only — use these to test your understanding.

---

## Category 1: Foundational Motivation and Design

1. Before Java 9, the classpath provided no encapsulation at the JAR boundary. Walk me through two specific, concrete failure modes that JPMS was designed to prevent, and explain precisely how each is addressed.

2. The JDK itself was modularized in Java 9 into roughly 90 modules. What were the architectural driving forces behind modularizing the JDK itself, and what were the risks and tradeoffs of that decision?

3. JPMS and OSGi both address modularity in Java. If a client is considering migrating a large OSGi-based application to JPMS, what would you tell them about the differences in the two systems' approaches to versioning, dynamic loading, and encapsulation?

4. How does the module system's approach to encapsulation differ from the access control already provided by the `public`, `protected`, `private`, and package-private modifiers in Java?

5. A colleague argues that Maven/Gradle dependency management already solves the problems JPMS is meant to address, making JPMS unnecessary. How would you respond?

6. What was Project Jigsaw and how long did it take to land in the JDK? What were the major points of contention in the community during its development?

---

## Category 2: Core Directives and Semantics

7. Explain the precise semantic difference between `exports com.example.api` and `opens com.example.api`. In what scenario would you need both on the same package, and what would that look like?

8. What is implied readability (`requires transitive`) and when is it architecturally mandatory rather than merely convenient? Give a concrete example where omitting `requires transitive` from a library module would cause a compilation failure in a downstream consumer.

9. A module uses `exports com.example.internal to com.example.test`. What exactly does this grant, and what does it not grant? Can `com.example.test` use reflection to access private fields of classes in `com.example.internal`?

10. What is the difference between `requires static` and a regular `requires`? At what point in the lifecycle does the difference matter, and what happens if a `requires static` module is absent at runtime?

11. A module declares `open module com.example.legacy { ... }`. What is the complete effect of this `open` keyword on the module level? How does this differ from placing `opens` on individual packages?

12. Can a module export a package that it does not own — for example, if the package comes from a transitive dependency? What happens if you try?

13. What is a split package? Explain why JPMS prohibits split packages across named modules at the JVM level. What error do you see at startup, and at what phase is it detected?

---

## Category 3: Named vs. Automatic vs. Unnamed Modules

14. A senior engineer on your team says, "I put all our third-party JARs on the module path and everything works." Three months later, they push a library update and the application crashes at startup with a module resolution error. Walk through two likely causes and how you would diagnose and fix each.

15. What is an automatic module? How is its name determined when no `Automatic-Module-Name` manifest attribute is present? Why is depending on a filename-derived module name in a published artifact dangerous?

16. A named module cannot directly `requires` the unnamed module. Explain the asymmetry: why can the unnamed module read named modules, but not vice versa? What does this mean for migrating a large application where some JARs cannot be modularized?

17. Explain the risk described in the JPMS community as "Module Hell." Under what conditions does it arise, and what is the guidance for library maintainers to avoid it?

18. You have a Spring Boot application running with 200+ JARs, most of which are non-modular. Describe your strategy for migrating to JPMS. Which JARs would you tackle first? How would you handle JARs that have no `Automatic-Module-Name` and whose filenames are version-dependent?

---

## Category 4: Strong Encapsulation and Reflection

19. Before Java 9, `Field.setAccessible(true)` would succeed for any caller. After Java 9, under what exact conditions does it throw `InaccessibleObjectException`? What flag can you use to restore pre-Java-9 behavior, and why is that flag being phased out?

20. Your application uses a framework that reads private fields via reflection. The framework's maintainers say "it's fully modular now." What specific entries would you expect to see in your `module-info.java` to grant the framework reflective access without fully opening your module?

21. Explain the distinction between `--add-exports` and `--add-opens` as JVM launch flags. Given that both can bypass module encapsulation, under what conditions would you accept each as a long-term solution in a production application?

22. A Spring Boot application fails at startup with `Unable to make field private final java.util.HashMap java.util.Properties.map accessible: module java.base does not 'opens java.util' to unnamed module`. Walk through what this error means and the two correct ways to fix it — one involving `module-info.java` and one using JVM flags.

23. What is the `--illegal-access` flag introduced in Java 9? What were its permitted values, what was its default behavior in Java 9, and when was it removed? What replaced it?

---

## Category 5: ServiceLoader and SPI Pattern

24. Describe the full flow of using `ServiceLoader` in a fully modular application: what the consumer module declares, what the provider module declares, and exactly how the runtime wires them together without the consumer having a compile-time dependency on the provider's concrete class.

25. Can a provider module's implementation class be in a non-exported package when using `provides ... with`? Explain what JPMS does to allow `ServiceLoader` to instantiate the implementation without that package being exported.

26. You have an existing pre-Java-9 SPI implementation using `META-INF/services/` files. When migrating to JPMS, which takes precedence: the `META-INF/services/` file or the `provides ... with` declaration in `module-info.java`? What happens if both are present?

27. A `ServiceLoader.load()` call returns an empty iterator. List four distinct reasons this could happen in a JPMS-based application and how you would diagnose each one.

---

## Category 6: Tooling — jdeps, jlink, jmod

28. Walk through the complete workflow you would use to create a minimal custom JRE for a microservice using `jdeps` and `jlink`. What are the limitations of `jdeps` when the application uses reflection heavily, and how do you compensate?

29. What is `jmod` and how does it differ from a modular JAR? When would you use `jmod` format versus a modular JAR?

30. You run `jdeps --check com.example.mymodule --module-path mods` and see warnings about split packages and missing `requires`. Describe how you would use `jdeps` output to iteratively correct the `module-info.java` for a module being extracted from a legacy monolith.

---

## Category 7: Architecture, Pitfalls, and Real-World Design

31. How do you design module boundaries in a large domain-driven application? Should each bounded context be a module? What are the tradeoffs of fine-grained (many small modules) versus coarse-grained (few large modules) modularization?

32. Circular dependencies between modules are a hard error in JPMS. Describe a common architectural pattern you would use to resolve a circular dependency discovered during modularization, and what design principle it enforces.

33. A team wants to use JPMS modules as a microservice boundary — one deployable unit per module. What are the limitations of this approach? How does JPMS modularization relate (and not relate) to microservice decomposition?

34. You are tasked with modularizing a legacy 500-JAR enterprise application. Management wants all benefits of strong encapsulation in six months. Outline your phased approach, the metrics you would use to track progress, the biggest risks, and how you would handle dependencies on abandoned third-party libraries that will never add `module-info.java`.

35. How do build tools like Maven and Gradle interact with JPMS? When you compile a multi-module Maven project with `--module-source-path`, how does Maven ensure that `module-info.java` files are compiled correctly and in the right order? What pitfalls arise when mixing Maven multi-module projects with JPMS multi-module projects?

---

## Difficulty Breakdown

**Beginner (Questions 1-6, 7-10):** Core concepts, motivation, basic directives

**Intermediate (Questions 11-18, 19-23):** Module types, encapsulation, reflection issues

**Advanced (Questions 24-30):** ServiceLoader, tooling, migration workflows

**Architect-Level (Questions 31-35):** Design decisions, large-scale migration, architectural tradeoffs

---

## How to Use This List

1. **Self-assessment:** Try answering each question without looking at references. If you can't answer clearly, that's a knowledge gap to fill.

2. **Deep dive:** For questions you struggle with, go back to:
   - The working demo code in `src/main/java/modules/`
   - The deep dive guide in `docs/concepts/JPMS-DEEP-DIVE.md`
   - The module README in `docs/modules/MODULES-README.md`

3. **Practice:** The best way to learn JPMS is to **build something**. Extend the payment demo:
   - Add a third provider (e.g., crypto payments)
   - Introduce `opens` for a testing framework
   - Create a `jlink` custom runtime
   - Intentionally break things (circular deps, split packages) and fix them

4. **Interview prep:** Questions 8, 13, 14-17, 21-23, 24-25, 31-35 are the most commonly asked in senior/architect interviews.

---

## Quick Reference — Critical Concepts

| Concept | Key Question |
|---------|-------------|
| `requires transitive` | Q8 |
| Split packages | Q13 |
| Automatic modules | Q14, Q15 |
| Unnamed module asymmetry | Q16 |
| Module Hell | Q17 |
| `exports` vs `opens` | Q7, Q9 |
| Strong encapsulation | Q19, Q20, Q22 |
| `--add-exports` vs `--add-opens` | Q21 |
| ServiceLoader flow | Q24, Q25 |
| Non-exported providers | Q25 |
| `jlink` workflow | Q28 |
| Module boundary design | Q31 |
| Circular dependencies | Q32 |
| JPMS vs microservices | Q33 |
| Large-scale migration | Q34 |

---

Good luck! Remember: JPMS is about **encapsulation** and **explicit dependencies**. Every directive in `module-info.java` serves one of those two purposes.
