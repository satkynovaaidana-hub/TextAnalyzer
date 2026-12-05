import java.util.HashSet;
import java.util.List;

/** Basic statistics from the menu: counts, lengths, longest/shortest word, custom analysis. */
public class TextStats {

    public static int totalWords(List<String> words) {
        return words.size();
    }

    public static int uniqueWords(List<String> words) {
        return new HashSet<>(words).size();
    }

    public static double averageWordLength(List<String> words) {
        if (words.isEmpty()) {
            return 0.0;
        }
        int sum = 0;
        for (String w : words) {
            sum += w.length();
        }
        return (double) sum / words.size();
    }

    public static int sentenceCount(List<String> sentences) {
        return sentences.size();
    }

    /** First longest word in the text, or "" if there are no words. */
    public static String longestWord(List<String> words) {
        String best = "";
        for (String w : words) {
            if (w.length() > best.length()) {
                best = w;
            }
        }
        return best;
    }

    /** First shortest word in the text, or "" if there are no words. */
    public static String shortestWord(List<String> words) {
        String best = null;
        for (String w : words) {
            if (best == null || w.length() < best.length()) {
                best = w;
            }
        }
        return best == null ? "" : best;
    }

    // ---- Custom analysis: sentence length statistics ----

    /** Number of words in the longest sentence. */
    public static int longestSentenceLength(List<List<String>> sentenceTokens) {
        int max = 0;
        for (List<String> s : sentenceTokens) {
            max = Math.max(max, s.size());
        }
        return max;
    }

    /** Index (0-based) of the longest sentence, or -1 if there are none. */
    public static int longestSentenceIndex(List<List<String>> sentenceTokens) {
        int idx = -1;
        int max = -1;
        for (int i = 0; i < sentenceTokens.size(); i++) {
            if (sentenceTokens.get(i).size() > max) {
                max = sentenceTokens.get(i).size();
                idx = i;
            }
        }
        return idx;
    }

    public static double averageSentenceLength(List<String> words, List<String> sentences) {
        return sentences.isEmpty() ? 0.0 : (double) words.size() / sentences.size();
    }
}
