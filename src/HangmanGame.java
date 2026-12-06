import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class HangmanGame {

    public static final int MAX_WRONG = 6;

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.println("1 - Play game");
        System.out.println("2 - Run 10 tests");
        System.out.print("Choose mode: ");

        String choice = cleanText(input.nextLine());
        if (choice.equals("2")) {
            runTests("tests");
        } else {
            String[] words = {"JAVA", "STRING", "CHAR", "BUILDER", "METHOD", "SCANNER"};
            String secret = pickWord(words, input);
            playGame(secret, input);
        }
    }

    public static String cleanText(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toUpperCase();
    }

    public static String pickWord(String[] words, Scanner input) {
        System.out.print("Enter word index (0-" + (words.length - 1) + "): ");
        String line = input.nextLine().trim();
        int index = 0;
        if (line.length() > 0 && Character.isDigit(line.charAt(0))) {
            index = Integer.parseInt(line) % words.length;
        }
        return cleanText(words[index]);
    }

    public static StringBuilder createMask(String word) {
        StringBuilder mask = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            mask.append('_');
        }
        return mask;
    }

    public static boolean isSingleLetter(String text) {
        if (text.length() != 1) {
            return false;
        }
        char ch = text.charAt(0);
        return Character.isLetter(ch);
    }

    public static boolean alreadyUsed(String usedLetters, char guess) {
        return usedLetters.indexOf(guess) != -1;
    }

    public static boolean revealLetter(String secret, StringBuilder mask, char guess) {
        boolean found = false;
        for (int i = 0; i < secret.length(); i++) {
            if (secret.charAt(i) == guess) {
                mask.setCharAt(i, guess);
                found = true;
            }
        }
        return found;
    }

    public static boolean isSolved(StringBuilder mask) {
        return mask.indexOf("_") == -1;
    }

    public static String formatSpacedMask(StringBuilder mask) {
        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < mask.length(); i++) {
            spaced.append(mask.charAt(i));
            if (i < mask.length() - 1) {
                spaced.append(' ');
            }
        }
        return spaced.toString();
    }

    public static void playGame(String secret, Scanner input) {
        StringBuilder mask = createMask(secret);
        String usedLetters = "";
        int wrong = 0;

        while (wrong < MAX_WRONG && !isSolved(mask)) {
            System.out.println("Word: " + formatSpacedMask(mask));
            System.out.println("Used: " + usedLetters + " | Wrong: " + wrong + "/" + MAX_WRONG);
            System.out.print("Enter letter: ");

            if (!input.hasNextLine()) {
                break;
            }
            String guessText = cleanText(input.nextLine());

            if (!isSingleLetter(guessText)) {
                System.out.println("Invalid input. Enter one letter.");
                continue;
            }

            char guess = guessText.charAt(0);
            if (alreadyUsed(usedLetters, guess)) {
                System.out.println("Letter already used.");
                continue;
            }

            usedLetters = usedLetters + guess;
            if (revealLetter(secret, mask, guess)) {
                System.out.println("Hit!");
            } else {
                wrong++;
                System.out.println("Miss!");
            }
        }

        System.out.println("Final word: " + mask.toString());
        if (isSolved(mask)) {
            System.out.println("You win! Secret: " + secret);
        } else {
            System.out.println("You lose! Secret: " + secret);
        }
    }

    public static String runSingleTestCase(File inFile) {
        try {
            Scanner fileScanner = new Scanner(inFile);
            if (!fileScanner.hasNextLine()) {
                fileScanner.close();
                return "ERROR";
            }

            String secret = cleanText(fileScanner.nextLine());
            StringBuilder mask = createMask(secret);
            String usedLetters = "";
            int wrong = 0;
            int invalid = 0;

            while (fileScanner.hasNextLine() && wrong < MAX_WRONG && !isSolved(mask)) {
                String line = cleanText(fileScanner.nextLine());
                if (!isSingleLetter(line)) {
                    invalid++;
                    continue;
                }
                char guess = line.charAt(0);
                if (alreadyUsed(usedLetters, guess)) {
                    invalid++;
                    continue;
                }
                usedLetters = usedLetters + guess;
                if (!revealLetter(secret, mask, guess)) {
                    wrong++;
                }
            }
            fileScanner.close();

            boolean won = isSolved(mask);
            int score = won ? (secret.length() * 10 - wrong * 10) : 0;
            if (score < 0) {
                score = 0;
            }

            StringBuilder guessedList = new StringBuilder("[");
            for (int i = 0; i < usedLetters.length(); i++) {
                guessedList.append(usedLetters.charAt(i));
                if (i < usedLetters.length() - 1) {
                    guessedList.append(", ");
                }
            }
            guessedList.append("]");

            return "WORD=" + secret
                    + "|MASK=" + mask.toString()
                    + "|WRONG=" + wrong
                    + "|INVALID=" + invalid
                    + "|GUESSED=" + guessedList.toString()
                    + "|RESULT=" + (won ? "WIN" : "LOSE")
                    + "|SCORE=" + score;
        } catch (FileNotFoundException e) {
            return "FILE_NOT_FOUND";
        }
    }

    public static void runTests(String folderName) {
        int passed = 0;
        for (int i = 1; i <= 10; i++) {
            String num = (i < 10) ? ("0" + i) : ("" + i);
            File inFile = new File(folderName + "/test" + num + "_in.txt");
            File outFile = new File(folderName + "/test" + num + "_out.txt");

            String actual = runSingleTestCase(inFile);
            String expected = "";
            try {
                Scanner outScanner = new Scanner(outFile);
                if (outScanner.hasNextLine()) {
                    expected = outScanner.nextLine().trim();
                }
                outScanner.close();
            } catch (FileNotFoundException e) {
                expected = "";
            }

            if (actual.equals(expected)) {
                passed++;
                System.out.println("Test " + num + ": PASS");
            } else {
                System.out.println("Test " + num + ": FAIL");
                System.out.println("  Expected: " + expected);
                System.out.println("  Actual  : " + actual);
            }
        }
        System.out.println("Passed: " + passed + "/10");
    }
}