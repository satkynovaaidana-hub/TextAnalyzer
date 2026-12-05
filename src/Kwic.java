import java.util.ArrayList;
import java.util.List;

/** Keyword in Context (concordance): every occurrence with 4 words of context on each side. */
public class Kwic {

    public static final int CONTEXT = 4;

    public static List<String> find(List<String> words, String keyword) {
        List<String> lines = new ArrayList<>();
        String key = keyword.trim().toLowerCase();
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).equals(key)) {
                String left = String.join(" ", words.subList(Math.max(0, i - CONTEXT), i));
                String right = String.join(" ", words.subList(i + 1, Math.min(words.size(), i + 1 + CONTEXT)));
                lines.add(String.format("%32s [%s] %s", left, words.get(i), right));
            }
        }
        return lines;
    }
}
