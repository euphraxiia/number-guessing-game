package com.guessinggame.services;

import com.guessinggame.models.Difficulty;
import com.guessinggame.models.LeaderboardEntry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class LeaderboardService {
    public static final int MAX_ENTRIES = 10;

    private final Path filePath;
    private final Map<Difficulty, LeaderboardEntry[]> boards = new EnumMap<>(Difficulty.class);

    public LeaderboardService(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "filePath");
        for (Difficulty d : Difficulty.values()) {
            boards.put(d, new LeaderboardEntry[MAX_ENTRIES]);
        }
    }

    /**
     * Loads leaderboard entries from file if it exists
     */
    public void load() {
        if (!Files.exists(filePath)) {
            seedFromClasspathIfPossible();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                LeaderboardEntry entry = LeaderboardEntry.fromFileLine(trimmed);
                if (entry != null) {
                    addEntry(entry);
                }
            }
        } catch (IOException ignored) {
            // File issues should not crash the game
        }
    }

    private void seedFromClasspathIfPossible() {
        try {
            var stream = LeaderboardService.class.getClassLoader().getResourceAsStream("leaderboard.txt");
            if (stream == null) {
                return;
            }
            try (BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(stream, StandardCharsets.UTF_8))) {
                if (reader.readLine() == null) {
                    return;
                }
            }
            Files.writeString(filePath, "# difficulty|player|attempts|seconds|dateTime\n", StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // Missing resource is fine
        }
    }

    /**
     * Saves current leaderboard to file
     */
    public void save() {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            writer.write("# difficulty|player|attempts|seconds|dateTime");
            writer.newLine();
            for (Difficulty difficulty : Difficulty.values()) {
                LeaderboardEntry[] board = boards.get(difficulty);
                for (LeaderboardEntry entry : board) {
                    if (entry != null) {
                        writer.write(entry.toFileLine());
                        writer.newLine();
                    }
                }
            }
        } catch (IOException ignored) {
            // Saving failures should not crash the game
        }
    }

    public LeaderboardEntry[] getBoard(Difficulty difficulty) {
        return boards.get(difficulty).clone();
    }

    public void recordWin(Difficulty difficulty, String playerName, int attempts, long seconds) {
        LeaderboardEntry entry = new LeaderboardEntry(difficulty, playerName, attempts, seconds, LocalDateTime.now());
        addEntry(entry);
    }

    private void addEntry(LeaderboardEntry entry) {
        LeaderboardEntry[] board = boards.get(entry.getDifficulty());

        // Insert into first null slot or the last slot
        int insertAt = -1;
        for (int i = 0; i < board.length; i++) {
            if (board[i] == null) {
                insertAt = i;
                break;
            }
        }
        if (insertAt == -1) {
            insertAt = board.length - 1;
        }
        board[insertAt] = entry;

        // Insertion sort shows a basic sorting algorithm
        insertionSort(board);
    }

    private void insertionSort(LeaderboardEntry[] board) {
        for (int i = 1; i < board.length; i++) {
            LeaderboardEntry key = board[i];
            if (key == null) {
                continue;
            }

            int j = i - 1;
            while (j >= 0 && board[j] != null && compare(board[j], key) > 0) {
                board[j + 1] = board[j];
                j--;
            }
            board[j + 1] = key;
        }
    }

    private int compare(LeaderboardEntry a, LeaderboardEntry b) {
        int byAttempts = Integer.compare(a.getAttempts(), b.getAttempts());
        if (byAttempts != 0) {
            return byAttempts;
        }
        return Long.compare(a.getSeconds(), b.getSeconds());
    }
}

