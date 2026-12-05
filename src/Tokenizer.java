import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Splits text into lower-case word tokens. Numbers like 2.5 and words like don't stay whole. */
public class Tokenizer {

    // 1) dotted abbreviations (U.S., e.g.)  2) words/numbers with inner ' - or decimal/thousand separators
    private static final Pattern WORD = Pattern.compile(
            "(?:[A-Za-z]\\.){2,}[A-Za-z]?"
          + "|[A-Za-z0-9]+(?:['\\-][A-Za-z0-9]+|(?<=\\d)[.,](?=\\d)[0-9]+)*");

    public static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        Matcher m = WORD.matcher(text.replace('\u2019', '\''));
        while (m.find()) {
            String t = m.group().toLowerCase();
            if (t.endsWith(".")) {
                t = t.substring(0, t.length() - 1);
            }
            tokens.add(t);
        }
        return tokens;
    }
}
