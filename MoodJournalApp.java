import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MoodJournalApp {

    private static final String FILE_NAME = "mood_journal.txt";

    // Simple keyword-based sentiment lists
    private static final String[] POSITIVE_WORDS = {
            "happy", "good", "great", "awesome", "fantastic",
            "excited", "love", "nice", "fun", "joy", "grateful"
    };

    private static final String[] NEGATIVE_WORDS = {
            "sad", "bad", "angry", "upset", "tired",
            "depressed", "hate", "worried", "anxious", "stress", "stressed"
    };

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Personal Mood Journal ===");

        while (true) {
            System.out.println("\nMenu:");
            System.out.println("1. Add new journal entry");
            System.out.println("2. View all entries");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addEntry(scanner);
                    break;
                case "2":
                    viewEntries();
                    break;
                case "3":
                    System.out.println("Goodbye! Keep journaling.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }

    // Option 1: Add entry
    private static void addEntry(Scanner scanner) {
        System.out.println("\n--- Add New Entry ---");
        System.out.println("Write about your day (single paragraph).");
        System.out.print("> ");
        String text = scanner.nextLine().trim();

        if (text.isEmpty()) {
            System.out.println("Entry is empty. Not saved.");
            return;
        }

        String mood = detectMood(text);
        LocalDate today = LocalDate.now();

        JournalEntry entry = new JournalEntry(today, mood, text);

        // Append to file
        saveEntryToFile(entry);
        System.out.println("Entry saved! Detected mood: " + mood);
    }

    // Option 2: View entries
    private static void viewEntries() {
        System.out.println("\n--- All Journal Entries ---");
        List<JournalEntry> entries = readEntriesFromFile();

        if (entries.isEmpty()) {
            System.out.println("No entries found yet. Start journaling!");
            return;
        }

        for (JournalEntry entry : entries) {
            System.out.println("----------------------------");
            System.out.println("Date : " + entry.getDate());
            System.out.println("Mood : " + entry.getMood());
            System.out.println("Text : " + entry.getText());
        }
        System.out.println("----------------------------");
        System.out.println("Total entries: " + entries.size());
    }

    // Mood detection using simple keyword counts
    private static String detectMood(String text) {
        String lower = text.toLowerCase();

        int positiveScore = 0;
        int negativeScore = 0;

        for (String word : POSITIVE_WORDS) {
            if (lower.contains(word)) {
                positiveScore++;
            }
        }

        for (String word : NEGATIVE_WORDS) {
            if (lower.contains(word)) {
                negativeScore++;
            }
        }

        if (positiveScore > negativeScore && positiveScore > 0) {
            return "POSITIVE";
        } else if (negativeScore > positiveScore && negativeScore > 0) {
            return "NEGATIVE";
        } else {
            return "NEUTRAL";
        }
    }

    // Save a single entry to file (append mode)
    private static void saveEntryToFile(JournalEntry entry) {
        Path path = Paths.get(FILE_NAME);
        String line = entry.getDate() + "|" + entry.getMood() + "|" + entry.getText();

        try (BufferedWriter writer = Files.newBufferedWriter(path,
                Files.exists(path) ? java.nio.file.StandardOpenOption.APPEND
                                   : java.nio.file.StandardOpenOption.CREATE)) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error saving entry: " + e.getMessage());
        }
    }

    // Read all entries from file
    private static List<JournalEntry> readEntriesFromFile() {
        List<JournalEntry> entries = new ArrayList<>();
        Path path = Paths.get(FILE_NAME);

        if (!Files.exists(path)) {
            return entries; // empty list
        }

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                // Expected format: date|mood|text
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    LocalDate date = LocalDate.parse(parts[0]);
                    String mood = parts[1];
                    String text = parts[2];
                    entries.add(new JournalEntry(date, mood, text));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading entries: " + e.getMessage());
        }

        return entries;
    }
}

// Simple model class
class JournalEntry {
    private LocalDate date;
    private String mood;
    private String text;

    public JournalEntry(LocalDate date, String mood, String text) {
        this.date = date;
        this.mood = mood;
        this.text = text;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMood() {
        return mood;
    }

    public String getText() {
        return text;
    }
}
