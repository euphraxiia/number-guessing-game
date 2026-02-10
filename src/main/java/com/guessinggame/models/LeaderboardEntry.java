package com.guessinggame.models;

import java.time.LocalDateTime;
import java.util.Objects;

public final class LeaderboardEntry {
    private final Difficulty difficulty;
    private final String playerName;
    private final int attempts;
    private final long seconds;
    private final LocalDateTime dateTime;

    public LeaderboardEntry(Difficulty difficulty, String playerName, int attempts, long seconds, LocalDateTime dateTime) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.playerName = Objects.requireNonNull(playerName, "playerName");
        this.attempts = attempts;
        this.seconds = seconds;
        this.dateTime = Objects.requireNonNull(dateTime, "dateTime");
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getAttempts() {
        return attempts;
    }

    public long getSeconds() {
        return seconds;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String toFileLine() {
        return difficulty + "|" + playerName + "|" + attempts + "|" + seconds + "|" + dateTime;
    }

    public static LeaderboardEntry fromFileLine(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 5) {
            return null;
        }
        Difficulty difficulty = Difficulty.valueOf(parts[0].trim());
        String player = parts[1].trim();
        int attempts = Integer.parseInt(parts[2].trim());
        long seconds = Long.parseLong(parts[3].trim());
        LocalDateTime dateTime = LocalDateTime.parse(parts[4].trim());
        return new LeaderboardEntry(difficulty, player, attempts, seconds, dateTime);
    }
}

