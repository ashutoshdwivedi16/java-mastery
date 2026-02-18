package features.records;

import java.util.List;
import java.util.Objects;

/**
 * Feature 1: Records (Java 16+)
 *
 * Records are immutable data classes that automatically generate:
 * - constructor, getters, equals(), hashCode(), toString()
 * Eliminates boilerplate for pure data carriers.
 */
public class RecordsDemo {

    // --- 1A: Basic Record ---
    // Compiler auto-generates: constructor, accessors, equals, hashCode, toString
    record Point(double x, double y) {}

    // --- 1B: Record with Custom Logic ---
    record Person(String firstName, String lastName, int age) {

        // Compact canonical constructor — add validation here
        Person {
            if (age < 0) throw new IllegalArgumentException("Age cannot be negative: " + age);
            if (firstName == null || firstName.isBlank()) throw new IllegalArgumentException("First name required");
            firstName = firstName.trim();
            lastName  = lastName  == null ? "" : lastName.trim();
        }

        // Custom instance method
        String fullName() {
            return firstName + " " + lastName;
        }

        // Custom static factory
        static Person of(String firstName, String lastName, int age) {
            return new Person(firstName, lastName, age);
        }
    }

    // --- 1C: Generic Record ---
    record Pair<A, B>(A first, B second) {
        // Swap the pair values
        Pair<B, A> swapped() {
            return new Pair<>(second, first);
        }
    }

    // --- 1D: Record implementing an interface ---
    interface Shape {
        double area();
        double perimeter();
    }

    record Circle(double radius) implements Shape {
        Circle {
            if (radius <= 0) throw new IllegalArgumentException("Radius must be positive");
        }

        @Override
        public double area() { return Math.PI * radius * radius; }

        @Override
        public double perimeter() { return 2 * Math.PI * radius; }
    }

    record Rectangle(double width, double height) implements Shape {
        @Override
        public double area() { return width * height; }

        @Override
        public double perimeter() { return 2 * (width + height); }
    }

    // --- 1E: Nested record for a real-world use case ---
    record Address(String street, String city, String country) {}

    record Employee(String name, int id, Address address) {}

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 1: Records");
        System.out.println("=".repeat(60));

        // 1A: Basic Record
        System.out.println("\n--- 1A: Basic Record ---");
        Point p1 = new Point(3.0, 4.0);
        Point p2 = new Point(3.0, 4.0);
        System.out.println("Point       : " + p1);
        System.out.println("x accessor  : " + p1.x());
        System.out.println("y accessor  : " + p1.y());
        System.out.println("equals p2   : " + p1.equals(p2));   // true — structural equality
        System.out.println("hashCode eq : " + (p1.hashCode() == p2.hashCode()));

        // 1B: Record with custom logic
        System.out.println("\n--- 1B: Record with Custom Logic ---");
        Person alice = Person.of("  Alice ", "Smith", 30);
        System.out.println("Person    : " + alice);
        System.out.println("Full name : " + alice.fullName());
        System.out.println("Age       : " + alice.age());

        try {
            Person invalid = new Person("Bob", "Jones", -5);
        } catch (IllegalArgumentException e) {
            System.out.println("Validation: " + e.getMessage());
        }

        // 1C: Generic Record
        System.out.println("\n--- 1C: Generic Record ---");
        Pair<String, Integer> pair = new Pair<>("hello", 42);
        System.out.println("Pair    : " + pair);
        System.out.println("Swapped : " + pair.swapped());

        // 1D: Record implementing interface
        System.out.println("\n--- 1D: Records + Interfaces ---");
        List<Shape> shapes = List.of(new Circle(5.0), new Rectangle(4.0, 6.0));
        for (Shape s : shapes) {
            System.out.printf("%-20s area=%.2f, perimeter=%.2f%n",
                    s.getClass().getSimpleName(), s.area(), s.perimeter());
        }

        // 1E: Nested records
        System.out.println("\n--- 1E: Nested Records ---");
        Address addr = new Address("123 Main St", "Springfield", "USA");
        Employee emp  = new Employee("John Doe", 1001, addr);
        System.out.println("Employee : " + emp);
        System.out.println("City     : " + emp.address().city());

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  record Point(double x, double y) {}  <- full class in one line");
        System.out.println("  Compact constructor validates without repeating field names");
        System.out.println("  Records are implicitly final — cannot be extended");
        System.out.println("  Records can implement interfaces");
        System.out.println("=".repeat(60));
    }
}
