import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Builds the full text report (used by menu item "full report" and by the test runner). */
public class ReportBuilder {

    public static String build(String text, Set<String> stopWords, Set<String> positive, Set<String> negative) {
        Document doc = Document.of(text);
        List<String> words = doc.words;
        int totalWords = TextStats.totalWords(words);
        int sentences = TextStats.sentenceCount(doc.sentences);
        int syllables = SyllableCounter.total(words);
        SentimentAnalyzer.Result sentiment = SentimentAnalyzer.analyze(doc.sentenceTokens, positive, negative);

        StringBuilder sb = new StringBuilder();
        sb.append("=== TEXT ANALYSIS REPORT ===\n");
        sb.append("Total words: ").append(totalWords).append('\n');
        sb.append("Unique words: ").append(TextStats.uniqueWords(words)).append('\n');
        sb.append("Average word length: ").append(f2(TextStats.averageWordLength(words))).append('\n');
        sb.append("Sentences: ").append(sentences).append('\n');
        sb.append("Longest word: ").append(orNone(TextStats.longestWord(words))).append('\n');
        sb.append("Shortest word: ").append(orNone(TextStats.shortestWord(words))).append('\n');
        sb.append("Longest sentence (words): ").append(TextStats.longestSentenceLength(doc.sentenceTokens)).append('\n');
        sb.append("Average sentence length (words): ")
          .append(f2(TextStats.averageSentenceLength(words, doc.sentences))).append('\n');

        sb.append("\n--- Readability ---\n");
        sb.append("Total syllables: ").append(syllables).append('\n');
        double ease = Readability.fleschReadingEase(totalWords, sentences, syllables);
        sb.append("Flesch Reading Ease: ").append(f2(ease)).append(" (")
          .append(totalWords == 0 ? "n/a" : Readability.describeEase(ease)).append(")\n");
        sb.append("Flesch-Kincaid Grade Level: ")
          .append(f2(Readability.fleschKincaidGrade(totalWords, sentences, syllables))).append('\n');

        sb.append("\n--- Lexical diversity ---\n");
        sb.append("TTR: ").append(f2(LexicalStats.ttr(words))).append("%\n");
        sb.append("Top keywords (stop words removed): ")
          .append(LexicalStats.format(LexicalStats.topWords(words, stopWords, 5))).append('\n');
        sb.append("Repeated 2-grams: ")
          .append(LexicalStats.format(LexicalStats.topNgrams(doc.sentenceTokens, 2, stopWords, 5))).append('\n');
        sb.append("Repeated 3-grams: ")
          .append(LexicalStats.format(LexicalStats.topNgrams(doc.sentenceTokens, 3, stopWords, 5))).append('\n');

        sb.append("\n--- Sentiment ---\n");
        sb.append("Positive words: ").append(sentiment.positive).append('\n');
        sb.append("Negative words: ").append(sentiment.negative).append('\n');
        sb.append("Negations applied: ").append(sentiment.flipped);
        if (!sentiment.flippedWords.isEmpty()) {
            sb.append(" (").append(String.join(", ", sentiment.flippedWords)).append(')');
        }
        sb.append('\n');
        sb.append("Score: ").append(sentiment.score()).append('\n');
        sb.append("Overall: ").append(sentiment.label()).append('\n');
        return sb.toString();
    }

    private static String f2(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private static String orNone(String s) {
        return s.isEmpty() ? "none" : s;
    }
}
