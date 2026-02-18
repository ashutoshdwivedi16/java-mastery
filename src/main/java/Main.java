import features.records.RecordsDemo;
import features.sealed.SealedClassesDemo;
import features.patterns.PatternMatchingDemo;
import features.textblocks.TextBlocksDemo;
import features.virtualthreads.VirtualThreadsDemo;
import features.streams.StreamsDemo;
import features.collections.CollectionsDemo;
import features.optional.OptionalDemo;
import features.interfaces.InterfaceEnhancementsDemo;
import features.exceptions.ExceptionsDemo;

/**
 * Main runner — executes all Java modern feature demonstrations.
 *
 * Usage:
 *   javac -source 21 --enable-preview -d out $(find src -name "*.java")
 *   java --enable-preview -cp out Main
 *
 * Or run individual demos:
 *   java --enable-preview -cp out features.records.RecordsDemo
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("\n" + "#".repeat(60));
        System.out.println("# Java 17-21 Modern Features — Demo Suite");
        System.out.println("#".repeat(60));

        String feature = args.length > 0 ? args[0].toLowerCase() : "all";

        switch (feature) {
            case "records"     -> RecordsDemo.main(new String[]{});
            case "sealed"      -> SealedClassesDemo.main(new String[]{});
            case "patterns"    -> PatternMatchingDemo.main(new String[]{});
            case "textblocks"  -> TextBlocksDemo.main(new String[]{});
            case "threads"     -> VirtualThreadsDemo.main(new String[]{});
            case "streams"     -> StreamsDemo.main(new String[]{});
            case "collections" -> CollectionsDemo.main(new String[]{});
            case "optional"    -> OptionalDemo.main(new String[]{});
            case "interfaces"  -> InterfaceEnhancementsDemo.main(new String[]{});
            case "exceptions"  -> ExceptionsDemo.main(new String[]{});
            default -> {
                RecordsDemo.main(new String[]{});
                SealedClassesDemo.main(new String[]{});
                PatternMatchingDemo.main(new String[]{});
                TextBlocksDemo.main(new String[]{});
                VirtualThreadsDemo.main(new String[]{});
                StreamsDemo.main(new String[]{});
                CollectionsDemo.main(new String[]{});
                OptionalDemo.main(new String[]{});
                InterfaceEnhancementsDemo.main(new String[]{});
                ExceptionsDemo.main(new String[]{});
            }
        }

        System.out.println("\n" + "#".repeat(60));
        System.out.println("# All demos complete.");
        System.out.println("#".repeat(60));
    }
}
