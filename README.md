# Text Analyzer: a text analysis tool in Java

**Author:** Satkynova Aidana  **Group:** SCA-25A  **College:** IT Business College
**Project:** Text Analyzer (string processing in Java)

- 📽 Presentation: _[https://canva.link/vdnu58atov2rxbt]_
- 🎥 Video demo (20 min): _[https://drive.google.com/file/d/16Lq6yF_CmGWQejdu99GA7Kbo4CbGTQ4R/view?usp=sharing]_

## Overview

Text Analyzer is a console application that reads a text file (an article, an essay or a customer review) and calculates statistics, readability scores, lexical diversity, repeated phrases and sentiment.

### Design

The code is split into small modules. Each class has one job, and the text is parsed only once.

| File | Purpose |
|------|---------|
| `Main.java` | console menu and file path input |
| `FileLoader.java` | reads the text and the word lists, writes the report |
| `SentenceSplitter.java` | smart sentence splitting |
| `Tokenizer.java` | splits text into words with a regular expression |
| `Document.java` | stores sentences and words, so they are not recomputed |
| `TextStats.java` | word counts, average length, longest/shortest word, **custom feature** |
| `SyllableCounter.java` | heuristic syllable counting |
| `Readability.java` | Flesch Reading Ease and Flesch-Kincaid Grade Level |
| `LexicalStats.java` | TTR, keywords, 2-grams and 3-grams |
| `SentimentAnalyzer.java` | negation-aware sentiment analysis |
| `Kwic.java` | bonus: concordance (4 words on the left and right) |
| `ReportBuilder.java` | builds the full report |
| `TestRunner.java` | runs the tests from the `tests/` folder |

### Algorithms and data structures

- **Sentence splitting:** a character-by-character scan. A run of `. ! ?` ends a sentence, except after an abbreviation (`Dr.`, `Mr.`, `Ms.`, `e.g.`, `i.e.`, `U.S.`, `Prof.`), inside a decimal number (`2.5`) or in an ellipsis (`...`). The word before the period is checked in a `Set<String>` of known abbreviations.
- **Tokenization:** a regular expression keeps `2.5`, `don't` and `U.S.` as single tokens.
- **Syllables:** counts groups of consecutive vowels `a e i o u y`, subtracts 1 for a silent final `-e` (except `-le`, as in *table*), and returns at least 1.
- **Readability:**
  - Flesch Reading Ease = 206.835 − 1.015 × (words / sentences) − 84.6 × (syllables / words)
  - Flesch-Kincaid Grade Level = 0.39 × (words / sentences) + 11.8 × (syllables / words) − 15.59
- **TTR:** unique words (`HashSet`) / total words × 100%.
- **Keywords:** word frequencies in a `HashMap<String, Integer>`, stop words (from `stopwords.txt`) removed, sorted by frequency and then alphabetically.
- **N-grams:** a sliding window inside each sentence (never crossing sentence boundaries). Only phrases that repeat at least twice and do not start or end with a stop word are kept.
- **Sentiment:** words from `positive.txt` and `negative.txt`. If `not`, `never`, `no` or `hardly` appears within 2 words before a sentiment word, its polarity is flipped. A negation does not carry over to the next sentence.
- **KWIC:** token-level search that prints 4 words of context on each side.

### Problems and limitations

- An ellipsis never splits a sentence, except at the very end of the text (`Well... I am not sure.` is one sentence).
- The abbreviation list is finite. `etc.` and initials like `J. K. Rowling` are not handled.
- The syllable counter is a heuristic and can miscount rare words.
- Contractions with `n't` (`don't`) are not treated as negations. Only the four words from the task are.

### Possible improvements

- Load the abbreviation and negation lists from external files.
- Add support for `n't` contractions and for the Russian language.
- Export the report to JSON.

## How to run (IntelliJ IDEA)

1. Open the project folder (`File → Open`) and mark `src` as **Sources Root**.
2. Run `Main`. The working directory must be the project root, so that the `data/` folder is found.
3. Enter a file path, for example `article_input.txt`, and choose a menu option.

From the terminal:

```
javac -d out src/*.java
java -cp out Main
```

## Menu

| Option | Action |
|--------|--------|
| 1 | Total words |
| 2 | Unique words |
| 3 | Average word length |
| 4 | Number of sentences |
| 5 | Most frequent words |
| 6 | Longest word |
| 7 | Shortest word |
| **8** | **Custom feature: sentence length statistics** |
| 9 | Readability (Flesch, Flesch-Kincaid) |
| 10 | TTR, keywords and n-grams |
| 11 | Sentiment analysis with negation |
| 12 | KWIC concordance (bonus) |
| 13 | Save the full report to `analysis_report.txt` |
| 14 | Load another file |
| 0 | Exit |

## Tests

The `tests/` folder has 14 pairs of files: `input_NN.txt` and `expected_NN.txt`.

| # | What it checks |
|---|----------------|
| 01 | the sample from the task |
| 02 | empty file |
| 03 | abbreviations: Dr., Mr., Ms., e.g., i.e., U.S., Prof. |
| 04 | decimal numbers and versions (2.5, 3.14159, 1.2.3) |
| 05 | ellipsis |
| 06 | text without punctuation |
| 07 | negations (not, never, hardly, no) |
| 08 | repeated 2-grams and 3-grams |
| 09 | a single word |
| 10 | `?!`, `??`, `!!!` |
| 11 | syllables: table, apple, make, queue |
| 12 | a real review, with a negation outside the 2-word window |
| 13 | stop words only |
| 14 | line breaks and a missing final period |

To run the tests, run `TestRunner` from the project root. It prints `PASS` or `FAIL` for each test and the total at the end.

## Screenshots

**Menu**
![Menu](01_menu.png)

**Basic statistics**
![Basic statistics](02_basic_stats.png)

**Readability and custom feature**
![Readability](03_readability.png)

**Keywords, TTR and n-grams**
![Keywords and n-grams](04_keywords_ngrams.png)

**Sentiment analysis with negation**
![Sentiment](05_sentiment.png)

**KWIC (bonus)**
![KWIC](06_kwic.png)

**Test results**
![Tests](07_tests.png)
