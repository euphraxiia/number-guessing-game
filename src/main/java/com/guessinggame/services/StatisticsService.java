package com.guessinggame.services;

import com.guessinggame.models.Difficulty;
import com.guessinggame.models.GameSession;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

public final class StatisticsService {
    private final List<GameSession> history = new ArrayList<>();

    /**
     * Adds a finished session to history
     * @param session session
     */
    public void addSession(GameSession session) {
        history.add(session);
    }

    public List<GameSession> getHistory() {
        return List.copyOf(history);
    }

    public int gamesPlayed() {
        return history.size();
    }

    public long gamesWon() {
        return history.stream().filter(GameSession::isWon).count();
    }

    public long gamesLost() {
        return history.stream().filter(s -> !s.isWon()).count();
    }

    public double winRate() {
        if (history.isEmpty()) {
            return 0.0;
        }
        return (double) gamesWon() / (double) history.size();
    }

    public OptionalDouble averageAttemptsForWins() {
        return history.stream()
                .filter(GameSession::isWon)
                .mapToInt(GameSession::getAttemptsUsed)
                .average();
    }

    public OptionalDouble averageSecondsForWins() {
        return history.stream()
                .filter(GameSession::isWon)
                .mapToLong(GameSession::durationSeconds)
                .average();
    }

    public int bestAttempts(Difficulty difficulty) {
        return history.stream()
                .filter(s -> s.isWon() && s.getDifficulty() == difficulty)
                .min(Comparator.comparingInt(GameSession::getAttemptsUsed))
                .map(GameSession::getAttemptsUsed)
                .orElse(0);
    }

    public double medianAttemptsForWins() {
        int[] attempts = history.stream()
                .filter(GameSession::isWon)
                .mapToInt(GameSession::getAttemptsUsed)
                .sorted()
                .toArray();

        if (attempts.length == 0) {
            return 0.0;
        }

        // This uses basic median logic to show an algorithm
        int mid = attempts.length / 2;
        if (attempts.length % 2 == 1) {
            return attempts[mid];
        }
        return (attempts[mid - 1] + attempts[mid]) / 2.0;
    }

    /**
     * Exports session history to CSV
     * @param path output path
     */
    public void exportHistoryToCsv(Path path) {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("difficulty,won,gaveUp,attemptsUsed,maxAttempts,seconds,hintsUsed");
            writer.newLine();
            for (GameSession s : history) {
                writer.write(s.getDifficulty()
                        + "," + s.isWon()
                        + "," + s.isGaveUp()
                        + "," + s.getAttemptsUsed()
                        + "," + s.getMaxAttempts()
                        + "," + s.durationSeconds()
                        + "," + s.getHintsUsed());
                writer.newLine();
            }
        } catch (IOException ignored) {
            // Export failures should not crash the game
        }
    }
}

