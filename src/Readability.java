/** Flesch Reading Ease and Flesch-Kincaid Grade Level. */
public class Readability {

    public static double fleschReadingEase(int words, int sentences, int syllables) {
        if (words == 0 || sentences == 0) {
            return 0.0;
        }
        return 206.835 - 1.015 * ((double) words / sentences) - 84.6 * ((double) syllables / words);
    }

    public static double fleschKincaidGrade(int words, int sentences, int syllables) {
        if (words == 0 || sentences == 0) {
            return 0.0;
        }
        return 0.39 * ((double) words / sentences) + 11.8 * ((double) syllables / words) - 15.59;
    }

    /** Human-readable description of the Flesch Reading Ease score. */
    public static String describeEase(double score) {
        if (score >= 90) return "Very easy";
        if (score >= 80) return "Easy";
        if (score >= 70) return "Fairly easy";
        if (score >= 60) return "Standard";
        if (score >= 50) return "Fairly difficult";
        if (score >= 30) return "Difficult";
        return "Very difficult";
    }
}
