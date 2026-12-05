import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/** Console menu of the Text Analyzer. Run from the project root so that data/ is found. */
public class Main {

    private static final String STOPWORDS_FILE = "data/stopwords.txt";
    private static final String POSITIVE_FILE = "data/positive.txt";
    private static final String NEGATIVE_FILE = "data/negative.txt";
    private static final String REPORT_FILE = "analysis_report.txt";

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Set<String> stopWords = FileLoader.loadWordSet(STOPWORDS_FILE);
        Set<String> positive = FileLoader.loadWordSet(POSITIVE_FILE);
        Set<String> negative = FileLoader.loadWordSet(NEGATIVE_FILE);

        Scanner in = new Scanner(System.in);
        Document doc = loadDocument(in);
        if (doc == null) {
            return;
        }
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1" -> System.out.println("Total words: " + TextStats.totalWords(doc.words));
                case "2" -> System.out.println("Unique words: " + TextStats.uniqueWords(doc.words));
                case "3" -> System.out.printf("Average word length: %.2f%n", TextStats.averageWordLength(doc.words));
                case "4" -> System.out.println("Sentences: " + TextStats.sentenceCount(doc.sentences));
                case "5" -> showTopWords(doc, stopWords);
                case "6" -> System.out.println("Longest word: " + orNone(TextStats.longestWord(doc.words)));
                case "7" -> System.out.println("Shortest word: " + orNone(TextStats.shortestWord(doc.words)));
                case "8" -> showSentenceStats(doc);
                case "9" -> showReadability(doc);
                case "10" -> showLexical(doc, stopWords);
                case "11" -> showSentiment(doc, positive, negative);
                case "12" -> showKwic(doc, in);
                case "13" -> saveReport(doc, stopWords, positive, negative);
                case "14" -> {
                    Document next = loadDocument(in);
                    if (next != null) {
                        doc = next;
                    }
                }
                case "0" -> running = false;
                default -> System.out.println("Unknown option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("===== TEXT ANALYZER =====");
        System.out.println(" 1. Total words");
        System.out.println(" 2. Unique words");
        System.out.println(" 3. Average word length");
        System.out.println(" 4. Number of sentences");
        System.out.println(" 5. Most frequent words");
        System.out.println(" 6. Longest word");
        System.out.println(" 7. Shortest word");
        System.out.println(" 8. Custom: sentence length statistics");
        System.out.println(" 9. Readability (Flesch, Flesch-Kincaid)");
        System.out.println("10. Lexical diversity, keywords, n-grams");
        System.out.println("11. Sentiment analysis (with negation)");
        System.out.println("12. KWIC concordance (bonus)");
        System.out.println("13. Save full report to " + REPORT_FILE);
        System.out.println("14. Load another file");
        System.out.println(" 0. Exit");
        System.out.print("Your choice: ");
    }

    /** Asks for a file path until a readable file is given (empty input cancels). */
    private static Document loadDocument(Scanner in) {
        while (true) {
            System.out.print("Enter path to a text file (empty to cancel): ");
            String path = in.nextLine().trim();
            if (path.isEmpty()) {
                return null;
            }
            try {
                Document doc = Document.of(FileLoader.readText(path));
                System.out.println("Loaded " + path + ": " + doc.words.size() + " words, "
                        + doc.sentences.size() + " sentences.");
                return doc;
            } catch (IOException e) {
                System.out.println("Cannot read file: " + e.getMessage());
            }
        }
    }

    private static void showTopWords(Document doc, Set<String> stopWords) {
        System.out.println("Most frequent words (stop words removed):");
        for (Map.Entry<String, Integer> e : LexicalStats.topWords(doc.words, stopWords, 10)) {
            System.out.printf("  %-15s %d%n", e.getKey(), e.getValue());
        }
    }

    private static void showSentenceStats(Document doc) {
        int idx = TextStats.longestSentenceIndex(doc.sentenceTokens);
        System.out.printf("Average sentence length: %.2f words%n",
                TextStats.averageSentenceLength(doc.words, doc.sentences));
        if (idx >= 0) {
            System.out.println("Longest sentence (" + doc.sentenceTokens.get(idx).size() + " words):");
            System.out.println("  " + doc.sentences.get(idx));
        }
    }

    private static void showReadability(Document doc) {
        int w = doc.words.size();
        int s = doc.sentences.size();
        int syl = SyllableCounter.total(doc.words);
        double ease = Readability.fleschReadingEase(w, s, syl);
        System.out.println("Total syllables: " + syl);
        System.out.printf("Flesch Reading Ease: %.2f (%s)%n", ease, w == 0 ? "n/a" : Readability.describeEase(ease));
        System.out.printf("Flesch-Kincaid Grade Level: %.2f%n", Readability.fleschKincaidGrade(w, s, syl));
    }

    private static void showLexical(Document doc, Set<String> stopWords) {
        System.out.printf("TTR: %.2f%%%n", LexicalStats.ttr(doc.words));
        System.out.println("Top keywords: " + LexicalStats.format(LexicalStats.topWords(doc.words, stopWords, 5)));
        System.out.println("Repeated 2-grams: "
                + LexicalStats.format(LexicalStats.topNgrams(doc.sentenceTokens, 2, stopWords, 5)));
        System.out.println("Repeated 3-grams: "
                + LexicalStats.format(LexicalStats.topNgrams(doc.sentenceTokens, 3, stopWords, 5)));
    }

    private static void showSentiment(Document doc, Set<String> positive, Set<String> negative) {
        SentimentAnalyzer.Result r = SentimentAnalyzer.analyze(doc.sentenceTokens, positive, negative);
        System.out.println("Positive words: " + r.positive);
        System.out.println("Negative words: " + r.negative);
        System.out.println("Negations applied: " + r.flipped
                + (r.flippedWords.isEmpty() ? "" : " (" + String.join(", ", r.flippedWords) + ")"));
        System.out.println("Score: " + r.score() + " -> " + r.label());
    }

    private static void showKwic(Document doc, Scanner in) {
        System.out.print("Keyword: ");
        String keyword = in.nextLine();
        List<String> lines = Kwic.find(doc.words, keyword);
        if (lines.isEmpty()) {
            System.out.println("No occurrences of \"" + keyword.trim() + "\".");
            return;
        }
        System.out.println(lines.size() + " occurrence(s):");
        lines.forEach(System.out::println);
    }

    private static void saveReport(Document doc, Set<String> stopWords, Set<String> pos, Set<String> neg) {
        try {
            FileLoader.writeText(REPORT_FILE, ReportBuilder.build(doc.text, stopWords, pos, neg));
            System.out.println("Report saved to " + REPORT_FILE);
        } catch (IOException e) {
            System.out.println("Cannot write report: " + e.getMessage());
        }
    }

    private static String orNone(String s) {
        return s.isEmpty() ? "none" : s;
    }
}
