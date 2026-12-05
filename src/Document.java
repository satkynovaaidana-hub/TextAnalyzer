import java.util.ArrayList;
import java.util.List;

/** A parsed text: sentences and word tokens, computed once and shared by all analyses. */
public class Document {
    public final String text;
    public final List<String> sentences;
    public final List<List<String>> sentenceTokens;   // tokens of each sentence
    public final List<String> words;                  // all tokens in order

    private Document(String text, List<String> sentences, List<List<String>> sentenceTokens, List<String> words) {
        this.text = text;
        this.sentences = sentences;
        this.sentenceTokens = sentenceTokens;
        this.words = words;
    }

    public static Document of(String text) {
        List<String> sentences = SentenceSplitter.split(text);
        List<List<String>> perSentence = new ArrayList<>();
        List<String> all = new ArrayList<>();
        for (String s : sentences) {
            List<String> tokens = Tokenizer.tokenize(s);
            perSentence.add(tokens);
            all.addAll(tokens);
        }
        return new Document(text, sentences, perSentence, all);
    }
}
