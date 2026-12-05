import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Lexicon-based sentiment analysis with a 2-word look-back window for negations. */
public class SentimentAnalyzer {

    private static final Set<String> NEGATIONS = Set.of("not", "never", "no", "hardly");
    private static final int WINDOW = 2;

    public static class Result {
        public int positive;
        public int negative;
        public int flipped;
        public final List<String> flippedWords = new ArrayList<>();

        public int score() {
            return positive - negative;
        }

        public String label() {
            if (score() > 0) return "Positive";
            if (score() < 0) return "Negative";
            return "Neutral";
        }
    }

    /** Negations never carry over to the next sentence, so sentences are analysed separately. */
    public static Result analyze(List<List<String>> sentenceTokens, Set<String> positiveWords, Set<String> negativeWords) {
        Result r = new Result();
        for (List<String> tokens : sentenceTokens) {
            for (int i = 0; i < tokens.size(); i++) {
                String w = tokens.get(i);
                boolean pos = positiveWords.contains(w);
                boolean neg = negativeWords.contains(w);
                if (!pos && !neg) {
                    continue;
                }
                String negation = negationBefore(tokens, i);
                if (negation != null) {
                    boolean oldPos = pos;
                    pos = neg;
                    neg = oldPos;
                    r.flipped++;
                    r.flippedWords.add(negation + " " + w);
                }
                if (pos) r.positive++;
                if (neg) r.negative++;
            }
        }
        return r;
    }

    /** Returns the closest negation word within WINDOW words before idx, or null. */
    static String negationBefore(List<String> tokens, int idx) {
        for (int k = 1; k <= WINDOW; k++) {
            if (idx - k >= 0 && NEGATIONS.contains(tokens.get(idx - k))) {
                return tokens.get(idx - k);
            }
        }
        return null;
    }
}
