Author: [Satkynova Aidana]  Group: [Sca-25a]Project: Text Analyzer (String Processing in Java)

📽 Presentation: [https://canva.link/vdnu58atov2rxbt]

🎥 Video Demo (20 min): [insert link]

Overview
A console program that reads a text file (article, essay, review) and computes statistics, readability, lexical richness, n-grams, and sentiment.

Design
The code is split into small modules, each responsible for one task:

File	Purpose
Main.java	menu and file path input
FileLoader.java	reading text and word lists, writing report
SentenceSplitter.java	smart sentence splitting
Tokenizer.java	word tokenization (regex)
Document.java	stores sentences and words, computed once
TextStats.java	word counts, unique words, average length, longest/shortest word, custom feature
SyllableCounter.java	heuristic syllable counting
Readability.java	Flesch Reading Ease and Flesch-Kincaid Grade Level
LexicalStats.java	TTR, keywords, 2-grams and 3-grams
SentimentAnalyzer.java	negation-aware sentiment analysis
Kwic.java	bonus: concordance (4 words left and right)
ReportBuilder.java	builds the full report
TestRunner.java	runs tests from the tests/ folder
Algorithms and Data Structures
Sentence Splitting: character-by-character scan; a sequence of . ! ? marks a sentence end, except for abbreviations (Dr., Mr., Ms., e.g., i.e., U.S.), decimal numbers (2.5), and ellipses (...). To check for an abbreviation, the word before the period is extracted and looked up in a Set<String>.

Tokenization: regular expression that keeps 2.5, don't, and U.S. as single tokens.

Syllables: contiguous vowel groups a e i o u y; minus 1 for silent trailing -e (except -le); minimum of 1.

Readability: Flesch Reading Ease = 206.835 − 1.015·(words/sentences) − 84.6·(syllables/words); Grade Level = 0.39·(words/sentences) + 11.8·(syllables/words) − 15.59.

TTR: HashSet of unique words / total words · 100%.

Keywords: HashMap<String,Integer> of frequencies, stop-words in a HashSet, sorted by frequency, then alphabetically.

N-Grams: sliding window over each sentence (does not cross sentence boundaries), repeated only (greater than or equal to 2 times), does not start or end with a stop-word.

Sentiment: words from positive.txt / negative.txt; if not, never, no, or hardly appears within 2 words before it, polarity is flipped. Negation does not carry over into the next sentence.

KWIC: token search, outputting 4 words on the left and 4 on the right.

Issues and Limitations
Ellipses never split a sentence, except at the end of the text (Well... I am not sure. is one sentence).

The abbreviation list is finite; etc. and initials (J. K. Rowling) are not handled.

Syllable counting is a heuristic and makes mistakes on rare words.

Contractions ending in n't (don't) are not handled; only the 4 words from the prompt are used.

Possible Improvements
Load abbreviation and negation lists from files; support n't.

Add Russian language support; save reports as JSON.

How to Run (IntelliJ IDEA)
Open the project folder (File → Open) and mark src as Sources Root.

Run Main (working directory set to the project root so the data/ folder is found).

Enter a path, such as article_input.txt, and choose menu options.

Via console:

Plaintext
javac -d out src/*.java
java -cp out Main
Menu
1 total words · 2 unique words · 3 average word length · 4 sentences · 5 frequent words · 6 longest word · 7 shortest word · 8 custom feature: sentence length statistics · 9 readability · 10 TTR and n-grams · 11 sentiment · 12 KWIC (bonus) · 13 save analysis_report.txt · 14 change file · 0 exit

Tests
The tests/ folder contains 14 pairs of input_NN.txt → expected_NN.txt files:

#	What It Tests
01	sample from assignment
02	empty file
03	abbreviations Dr., Mr., Ms., e.g., i.e., U.S., Prof.
04	decimal numbers and versions (2.5, 3.14159, 1.2.3)
05	ellipsis
06	text without punctuation
07	negations (not, never, hardly, no)
08	repeated 2-grams and 3-grams
09	single word
10	?!, ??, !!!
11	syllables: table, apple, make, queue
12	real review (negation outside the 2-word window)
13	stop-words only
14	line breaks and text without a trailing period
Run: execute TestRunner (from the project root) — it prints PASS/FAIL for each test.

Screenshots
[insert screenshots: menu, readability result, sentiment, KWIC, test run]