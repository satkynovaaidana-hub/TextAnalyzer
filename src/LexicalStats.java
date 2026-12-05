import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Lexical diversity (TTR), keyword ranking and n-gram extraction. */
public class LexicalStats {

    /** Type-Token Ratio = unique words / total words * 100. */
    public static double ttr(List<String> words) {
        if (words.isEmpty()) {
            return 0.0;
        }
        return 100.0 * new HashSet<>(words).size() / words.size();
    }

    public static Map<String, Integer> frequencies(List<String> words) {
        Map<String, Integer> freq = new HashMap<>();
        for (String w : words) {
            freq.merge(w, 1, Integer::sum);
        }
        return freq;
    }

    /** Top-k most frequent words after removing stop words. */
    public static List<Map.Entry<String, Integer>> topWords(List<String> words, Set<String> stopWords, int k) {
        List<String> filtered = new ArrayList<>();
        for (String w : words) {
            if (!stopWords.contains(w)) {
                filtered.add(w);
            }
        }
        return rank(frequencies(filtered), 1, k);
    }

    /**
     * Top-k repeated n-grams (n = 2 or 3). N-grams never cross a sentence boundary,
     * must occur at least twice and may not start or end with a stop word.
     */
    public static List<Map.Entry<String, Integer>> topNgrams(List<List<String>> sentenceTokens, int n,
                                                             Set<String> stopWords, int k) {
        Map<String, Integer> counts = new HashMap<>();
        for (List<String> tokens : sentenceTokens) {
            for (int i = 0; i + n <= tokens.size(); i++) {
                String first = tokens.get(i);
                String last = tokens.get(i + n - 1);
                if (stopWords.contains(first) || stopWords.contains(last)) {
                    continue;
                }
                counts.merge(String.join(" ", tokens.subList(i, i + n)), 1, Integer::sum);
            }
        }
        return rank(counts, 2, k);
    }

    /** Sorts by count (desc) then alphabetically, keeps entries with count >= minCount, returns first k. */
    private static List<Map.Entry<String, Integer>> rank(Map<String, Integer> counts, int minCount, int k) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() >= minCount) {
                list.add(e);
            }
        }
        list.sort((a, b) -> {
            int byCount = Integer.compare(b.getValue(), a.getValue());
            return byCount != 0 ? byCount : a.getKey().compareTo(b.getKey());
        });
        return list.size() > k ? list.subList(0, k) : list;
    }

    /** Formats ranking entries as "word (3), other (2)". */
    public static String format(List<Map.Entry<String, Integer>> entries) {
        if (entries.isEmpty()) {
            return "none";
        }
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Integer> e : entries) {
            parts.add(e.getKey() + " (" + e.getValue() + ")");
        }
        return String.join(", ", parts);
    }
}
