import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Smart sentence splitter. Splits on '.', '!' and '?' but NOT on
 * abbreviations (Dr., Mr., Ms., e.g., i.e., U.S.), decimal numbers (2.5)
 * or ellipses (...).
 */
public class SentenceSplitter {

    private static final Set<String> ABBREVIATIONS =
            Set.of("dr", "mr", "mrs", "ms", "prof", "vs", "e.g", "i.e", "u.s");
    private static final String CLOSING = "\"')\u201D\u2019]";

    public static List<String> split(String text) {
        List<String> sentences = new ArrayList<>();
        int n = text.length();
        int start = 0;
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (!isTerminator(c)) {
                i++;
                continue;
            }
            int runEnd = i;
            while (runEnd < n && isTerminator(text.charAt(runEnd))) {
                runEnd++;
            }
            if (isBoundary(text, i, runEnd)) {
                int end = runEnd;
                while (end < n && CLOSING.indexOf(text.charAt(end)) >= 0) {
                    end++;
                }
                addIfNotEmpty(sentences, text.substring(start, end));
                start = end;
                i = end;
            } else {
                i = runEnd;
            }
        }
        addIfNotEmpty(sentences, text.substring(start));
        return sentences;
    }

    private static boolean isTerminator(char c) {
        return c == '.' || c == '!' || c == '?';
    }

    /** Decides whether the run of terminators text[from, to) really ends a sentence. */
    private static boolean isBoundary(String text, int from, int to) {
        String run = text.substring(from, to);
        boolean onlyDots = run.chars().allMatch(ch -> ch == '.');
        if (!onlyDots) {
            return true;                              // ! or ? (also "?!", "...?")
        }
        if (run.length() > 1) {
            return skipSpaces(text, to) == text.length();   // ellipsis: only at the very end
        }
        return isSentenceEndingDot(text, from);
    }

    private static boolean isSentenceEndingDot(String text, int dot) {
        int n = text.length();
        int k = dot + 1;
        while (k < n && CLOSING.indexOf(text.charAt(k)) >= 0) {
            k++;
        }
        if (k < n && !Character.isWhitespace(text.charAt(k))) {
            return false;                             // 2.5, file.txt, U.S, e.g,
        }
        return !isAbbreviationBefore(text, dot);
    }

    private static boolean isAbbreviationBefore(String text, int dot) {
        int s = dot;
        while (s > 0 && (Character.isLetter(text.charAt(s - 1)) || text.charAt(s - 1) == '.')) {
            s--;
        }
        return ABBREVIATIONS.contains(text.substring(s, dot).toLowerCase());
    }

    private static int skipSpaces(String text, int i) {
        while (i < text.length() && Character.isWhitespace(text.charAt(i))) {
            i++;
        }
        return i;
    }

    private static void addIfNotEmpty(List<String> list, String s) {
        String t = s.trim();
        if (!t.isEmpty()) {
            list.add(t);
        }
    }
}
