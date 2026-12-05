import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

/**
 * Runs every tests/input_NN.txt through the analyzer and compares the report
 * with tests/expected_NN.txt. Use "--generate" to (re)create the expected files.
 */
public class TestRunner {

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.US);
        boolean generate = args.length > 0 && args[0].equals("--generate");
        Set<String> stop = FileLoader.loadWordSet("data/stopwords.txt");
        Set<String> pos = FileLoader.loadWordSet("data/positive.txt");
        Set<String> neg = FileLoader.loadWordSet("data/negative.txt");

        File[] inputs = new File("tests").listFiles((d, name) -> name.startsWith("input_") && name.endsWith(".txt"));
        if (inputs == null || inputs.length == 0) {
            System.out.println("No test inputs found in tests/ (run from the project root).");
            System.exit(1);
        }
        Arrays.sort(inputs);

        int passed = 0;
        for (File input : inputs) {
            String expectedPath = "tests/" + input.getName().replace("input_", "expected_");
            String actual = ReportBuilder.build(FileLoader.readText(input.getPath()), stop, pos, neg);
            if (generate) {
                FileLoader.writeText(expectedPath, actual);
                System.out.println("GENERATED " + expectedPath);
                continue;
            }
            boolean ok;
            try {
                ok = normalise(actual).equals(normalise(FileLoader.readText(expectedPath)));
            } catch (IOException e) {
                ok = false;
            }
            System.out.println((ok ? "PASS  " : "FAIL  ") + input.getName());
            if (ok) passed++;
        }
        if (!generate) {
            System.out.println(passed + "/" + inputs.length + " tests passed");
            System.exit(passed == inputs.length ? 0 : 1);
        }
    }

    private static String normalise(String s) {
        return s.replace("\r\n", "\n").stripTrailing();
    }
}
