import java.util.List;

/** Heuristic syllable counter. */
public class SyllableCounter {

    /**
     * Counts groups of consecutive vowels (a, e, i, o, u, y), subtracts a silent
     * final -e (but not -le, as in "table"), and returns at least 1.
     */
    public static int count(String word) {
        String w = word.toLowerCase().replaceAll("[^a-z]", "");
        if (w.isEmpty()) {
            return 1;
        }
        int syllables = 0;
        boolean inVowelGroup = false;
        for (int i = 0; i < w.length(); i++) {
            boolean vowel = isVowel(w.charAt(i));
            if (vowel && !inVowelGroup) {
                syllables++;
            }
            inVowelGroup = vowel;
        }
        if (w.endsWith("e") && !w.endsWith("le")) {
            syllables--;
        }
        return Math.max(1, syllables);
    }

    public static int total(List<String> words) {
        int sum = 0;
        for (String w : words) {
            sum += count(w);
        }
        return sum;
    }

    private static boolean isVowel(char c) {
        return "aeiouy".indexOf(c) >= 0;
    }
}
