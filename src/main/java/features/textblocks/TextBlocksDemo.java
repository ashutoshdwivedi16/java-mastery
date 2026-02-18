package features.textblocks;

/**
 * Feature 4: Text Blocks (Java 15+)
 *
 * Text blocks are multi-line string literals enclosed in triple quotes.
 * They eliminate explicit escape sequences for newlines and quotes,
 * and strip common leading whitespace automatically.
 */
public class TextBlocksDemo {

    // --- 4A: Basic text block ---
    static final String HAIKU = """
            An old silent pond
            A frog jumps into the pond
            Splash of silence
            """;

    // --- 4B: JSON string (no escaping needed) ---
    static String buildUserJson(String name, String email, int age) {
        return """
                {
                    "name": "%s",
                    "email": "%s",
                    "age": %d,
                    "active": true
                }
                """.formatted(name, email, age);
    }

    // --- 4C: HTML template ---
    static String buildHtmlPage(String title, String body) {
        return """
                <!DOCTYPE html>
                <html>
                  <head><title>%s</title></head>
                  <body>
                    <h1>%s</h1>
                    <p>%s</p>
                  </body>
                </html>
                """.formatted(title, title, body);
    }

    // --- 4D: SQL query ---
    static String buildSqlQuery(String table, String column, String value) {
        return """
                SELECT id, name, email, created_at
                FROM %s
                WHERE %s = '%s'
                  AND active = true
                ORDER BY created_at DESC
                LIMIT 10;
                """.formatted(table, column, value);
    }

    // --- 4E: Indentation control ---
    static void indentationDemo() {
        // The closing """ determines left margin stripping
        // Closing """ at column 0 -> no stripping beyond common indent
        String noStrip = """
hello
world
""";

        // Trailing \ suppresses the final newline
        String noNewline = """
                Line 1
                Line 2
                Line 3\
                """;

        // stripIndent() and stripTrailing() are text-block related instance methods
        String withSpaces = "   hello   \n   world   \n";
        String stripped = withSpaces.stripIndent();

        System.out.println("No-strip block:");
        System.out.println(noStrip);
        System.out.println("No trailing newline: |" + noNewline + "|");
        System.out.println("\nstripIndent() result:");
        System.out.print(stripped);
    }

    // --- 4F: Comparing old vs new ---
    static void comparison() {
        // Old style — multiple escapes, hard to read
        String oldJson = "{\n" +
                         "    \"name\": \"Alice\",\n" +
                         "    \"role\": \"admin\"\n" +
                         "}";

        // New style — text block
        String newJson = """
                {
                    "name": "Alice",
                    "role": "admin"
                }
                """;

        System.out.println("Old style JSON:\n" + oldJson);
        System.out.println("\nNew style JSON:\n" + newJson);
        System.out.println("Content equal: " + oldJson.equals(newJson.stripTrailing()));
    }

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("Feature 4: Text Blocks");
        System.out.println("=".repeat(60));

        // 4A
        System.out.println("\n--- 4A: Basic Text Block ---");
        System.out.print(HAIKU);

        // 4B
        System.out.println("\n--- 4B: JSON with .formatted() ---");
        System.out.print(buildUserJson("Alice", "alice@example.com", 30));

        // 4C
        System.out.println("--- 4C: HTML Template ---");
        System.out.print(buildHtmlPage("Welcome", "Hello from Java text blocks!"));

        // 4D
        System.out.println("--- 4D: SQL Query ---");
        System.out.print(buildSqlQuery("users", "email", "alice@example.com"));

        // 4E
        System.out.println("--- 4E: Indentation Control ---");
        indentationDemo();

        // 4F
        System.out.println("\n--- 4F: Old Style vs Text Block ---");
        comparison();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("Key points:");
        System.out.println("  \"\"\"...\"\"\"    -> text block, opening \"\"\" must be on its own line");
        System.out.println("  Indentation   -> stripped based on closing \"\"\" column position");
        System.out.println("  .formatted()  -> replaces String.format() for text blocks");
        System.out.println("  Trailing \\    -> suppresses the implicit trailing newline");
        System.out.println("=".repeat(60));
    }
}
