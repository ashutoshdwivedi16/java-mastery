package features.sealed;

import java.util.List;

/**
 * Feature 2: Sealed Classes and Interfaces (Java 17+)
 *
 * Sealed types restrict which classes can extend or implement them.
 * Enables exhaustive pattern matching and models closed type hierarchies precisely.
 */
public class SealedClassesDemo {

    // --- 2A: Sealed interface for shapes ---
    // Only these three classes may implement Shape
    sealed interface Shape permits Circle, Rectangle, Triangle {}

    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}
    // non-sealed means Triangle itself can be freely extended
    static final class Triangle implements Shape {
        final double base, height;
        Triangle(double base, double height) { this.base = base; this.height = height; }
        @Override public String toString() { return "Triangle[base=" + base + ", height=" + height + "]"; }
    }

    // --- 2B: Sealed interface for a payment hierarchy ---
    sealed interface Payment permits CreditCard, BankTransfer, Cryptocurrency {}

    record CreditCard(String cardNumber, double amount) implements Payment {}
    record BankTransfer(String iban, double amount) implements Payment {}
    record Cryptocurrency(String walletAddress, String coin, double amount) implements Payment {}

    // --- 2C: Multi-level sealed hierarchy — expression tree ---
    sealed interface Expr permits Num, Add, Mul, Neg {}

    record Num(double value) implements Expr {}
    record Add(Expr left, Expr right) implements Expr {}
    record Mul(Expr left, Expr right) implements Expr {}
    record Neg(Expr expr) implements Expr {}

    // Pattern match over a sealed type — compiler warns if a case is missing
    static double eval(Expr expr) {
        return switch (expr) {
            case Num(var v)         -> v;
            case Add(var l, var r)  -> eval(l) + eval(r);
            case Mul(var l, var r)  -> eval(l) * eval(r);
            case Neg(var e)         -> -eval(e);
        };
    }

    // --- Utility methods ---
    static double area(Shape shape) {
        return switch (shape) {
            case Circle c      -> Math.PI * c.radius() * c.radius();
            case Rectangle r   -> r.width() * r.height();
            case Triangle t    -> 0.5 * t.base * t.height;
        };
    }

    static String describePayment(Payment payment) {
        return switch (payment) {
            case CreditCard cc ->
                String.format("Credit card ending %s, amount $%.2f",
                        cc.cardNumber().substring(cc.cardNumber().length() - 4), cc.amount());
            case BankTransfer bt ->
                String.format("Bank transfer to %s, amount $%.2f", bt.iban(), bt.amount());
            case Cryptocurrency crypto ->
                String.format("Crypto transfer of %.4f %s to %s...",
                        crypto.amount(), crypto.coin(), crypto.walletAddress().substring(0, 6));
        };
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 2: Sealed Classes and Interfaces");
        System.out.println("=".repeat(60));

        // 2A: Sealed shapes
        System.out.println("\n--- 2A: Sealed Shape Hierarchy ---");
        List<Shape> shapes = List.of(new Circle(5), new Rectangle(4, 6), new Triangle(3, 8));

        for (Shape s : shapes) {
            System.out.printf("%-35s area = %.2f%n", s.toString(), area(s));
        }

        // 2B: Sealed payment hierarchy
        System.out.println("\n--- 2B: Sealed Payment Hierarchy ---");
        List<Payment> payments = List.of(
            new CreditCard("4111111111111234", 150.00),
            new BankTransfer("DE89370400440532013000", 2500.00),
            new Cryptocurrency("0xAbC123DeF456GH", "ETH", 0.5)
        );

        for (Payment p : payments) {
            System.out.println("  " + describePayment(p));
        }

        // 2C: Expression tree evaluation
        System.out.println("\n--- 2C: Sealed Expression Tree ---");
        // Represents: (3 + 4) * -(2) = 7 * -2 = -14
        Expr expr = new Mul(
            new Add(new Num(3), new Num(4)),
            new Neg(new Num(2))
        );
        System.out.println("Expression : (3 + 4) * -(2)");
        System.out.println("Result     : " + eval(expr));

        // Another expression: 10 + (2 * 3) = 16
        Expr expr2 = new Add(new Num(10), new Mul(new Num(2), new Num(3)));
        System.out.println("Expression : 10 + (2 * 3)");
        System.out.println("Result     : " + eval(expr2));

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  sealed   -> restricts which classes can extend/implement");
        System.out.println("  permits  -> explicit whitelist of permitted subtypes");
        System.out.println("  non-sealed -> opts a subtype back out of the restriction");
        System.out.println("  Switch over sealed type can be exhaustive (no default needed)");
        System.out.println("=".repeat(60));
    }
}
