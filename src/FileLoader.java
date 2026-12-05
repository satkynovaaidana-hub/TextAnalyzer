import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Reading and writing files (text, word lists, reports). */
public class FileLoader {

    /** Reads a whole text file as UTF-8, removes BOM and normalises line endings. */
    public static String readText(String path) throws IOException {
        String text = Files.readString(Path.of(path), StandardCharsets.UTF_8);
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
            text = text.substring(1);
        }
        return text.replace("\r\n", "\n");
    }

    /** Loads a word list (one word per line, '#' starts a comment) into a lower-case set. */
    public static Set<String> loadWordSet(String path) {
        Set<String> words = new HashSet<>();
        try {
            for (String line : Files.readAllLines(Path.of(path), StandardCharsets.UTF_8)) {
                String w = line.trim().toLowerCase();
                if (!w.isEmpty() && !w.startsWith("#")) {
                    words.add(w);
                }
            }
        } catch (IOException e) {
            System.out.println("Warning: cannot read " + path + " (" + e.getMessage() + ")");
        }
        return words;
    }

    /** Writes text to a file (UTF-8), overwriting it. */
    public static void writeText(String path, String content) throws IOException {
        Files.writeString(Path.of(path), content, StandardCharsets.UTF_8);
    }
}
