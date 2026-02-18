package features.patterns;

import java.util.List;

/**
 * Feature 3: Pattern Matching (Java 16-21)
 *
 * Covers:
 * - instanceof pattern matching (Java 16)
 * - switch expressions (Java 14+)
 * - switch pattern matching with guards (Java 21)
 * - Deconstruction patterns (Java 21)
 */
public class PatternMatchingDemo {

    // Supporting types
    sealed interface Shape permits Circle, Rect, Triangle {}
    record Circle(double radius) implements Shape {}
    record Rect(double w, double h) implements Shape {}
    record Triangle(double a, double b, double c) implements Shape {}

    record Point(int x, int y) {}

    // --- 3A: instanceof Pattern Matching ---
    static void instanceofPatterns() {
        System.out.println("\n--- 3A: instanceof Pattern Matching (Java 16) ---");

        Object[] objects = { "Hello", 42, 3.14, List.of(1, 2, 3), null };

        for (Object obj : objects) {
            // Old way (before Java 16):
            //   if (obj instanceof String) { String s = (String) obj; ... }
            // New way — bind variable in the condition:
            if (obj instanceof String s && s.length() > 3) {
                System.out.println("Long string   : \"" + s + "\" (length=" + s.length() + ")");
            } else if (obj instanceof Integer i) {
                System.out.println("Integer       : " + i * 2 + " (doubled)");
            } else if (obj instanceof Double d) {
                System.out.printf("Double        : %.4f (squared)%n", d * d);
            } else if (obj instanceof List<?> list) {
                System.out.println("List size     : " + list.size());
            } else {
                System.out.println("Other/null    : " + obj);
            }
        }
    }

    // --- 3B: Switch Expressions (arrow syntax) ---
    static void switchExpressions() {
        System.out.println("\n--- 3B: Switch Expressions ---");

        int[] days = { 1, 3, 6, 7, 9 };
        for (int day : days) {
            // Switch expression returns a value
            String type = switch (day) {
                case 1, 7 -> "Weekend";
                case 2, 3, 4, 5, 6 -> "Weekday";
                default -> "Unknown";
            };
            System.out.printf("  Day %d -> %s%n", day, type);
        }

        // Switch with yield (multi-statement arm)
        int score = 75;
        String grade = switch (score / 10) {
            case 10, 9 -> "A";
            case 8 -> "B";
            case 7 -> "C";
            case 6 -> {
                System.out.println("  (Just passed)");
                yield "D";
            }
            default -> "F";
        };
        System.out.println("  Score " + score + " -> Grade " + grade);
    }

    // --- 3C: Switch Pattern Matching with Guards (Java 21) ---
    static void switchPatternMatching() {
        System.out.println("\n--- 3C: Switch Pattern Matching with Guards (Java 21) ---");

        Object[] values = { "hello", "Hi", 100, -5, 3.14, 'A', null };

        for (Object val : values) {
            String result = switch (val) {
                case null -> "null value";
                case String s when s.length() > 3 -> "Long string: \"" + s + "\"";
                case String s -> "Short string: \"" + s + "\"";
                case Integer i when i < 0 -> "Negative int: " + i;
                case Integer i -> "Positive int: " + i;
                case Double d -> String.format("Double: %.2f", d);
                case Character c -> "Character: '" + c + "'";
                default -> "Unknown: " + val.getClass().getSimpleName();
            };
            System.out.println("  " + result);
        }
    }

    // --- 3D: Pattern Matching with Sealed Types (exhaustive) ---
    static double area(Shape shape) {
        // No default needed — compiler knows all subtypes of sealed Shape
        return switch (shape) {
            case Circle c  -> Math.PI * c.radius() * c.radius();
            case Rect r    -> r.w() * r.h();
            case Triangle t -> {
                // Heron's formula
                double s = (t.a() + t.b() + t.c()) / 2;
                yield Math.sqrt(s * (s - t.a()) * (s - t.b()) * (s - t.c()));
            }
        };
    }

    static void sealedPatternMatching() {
        System.out.println("\n--- 3D: Pattern Matching + Sealed Types ---");

        List<Shape> shapes = List.of(
            new Circle(5),
            new Rect(4, 6),
            new Triangle(3, 4, 5)
        );

        for (Shape s : shapes) {
            System.out.printf("  %-25s area = %.2f%n", s, area(s));
        }
    }

    // --- 3E: Record Deconstruction Patterns (Java 21) ---
    static void recordDeconstruction() {
        System.out.println("\n--- 3E: Record Deconstruction Patterns (Java 21) ---");

        Object[] values = {
            new Point(3, 4),
            new Point(0, 0),
            new Circle(7.0),
            "not a point"
        };

        for (Object obj : values) {
            // Deconstruct record components directly in the pattern
            String desc = switch (obj) {
                case Point(var x, var y) when x == 0 && y == 0 -> "Origin";
                case Point(var x, var y) -> "Point at (" + x + ", " + y + "), distance=" +
                        String.format("%.2f", Math.sqrt(x * x + y * y));
                case Circle(var r) -> "Circle with radius " + r;
                default -> "Other: " + obj;
            };
            System.out.println("  " + desc);
        }
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 3: Pattern Matching");
        System.out.println("=".repeat(60));

        instanceofPatterns();
        switchExpressions();
        switchPatternMatching();
        sealedPatternMatching();
        recordDeconstruction();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  instanceof String s  -> binds s without explicit cast");
        System.out.println("  switch (x) { case T t when guard -> ... }  -> guarded pattern");
        System.out.println("  Sealed types make switch exhaustive (no default needed)");
        System.out.println("  case Point(var x, var y) -> deconstructs record in-place");
        System.out.println("=".repeat(60));
    }
}
