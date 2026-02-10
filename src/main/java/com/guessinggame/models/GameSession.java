package com.guessinggame.models;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class GameSession {
    private final Difficulty difficulty;
    private final int targetNumber;
    private final int maxAttempts;
    private final Instant startTime;

    private Instant endTime;
    private boolean won;
    private boolean gaveUp;
    private int hintsUsed;
    private final List<Integer> guesses = new ArrayList<>();
    private final List<AchievementType> achievements = new ArrayList<>();

    public GameSession(Difficulty difficulty, int targetNumber, int maxAttempts, Instant startTime) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.targetNumber = targetNumber;
        this.maxAttempts = maxAttempts;
        this.startTime = Objects.requireNonNull(startTime, "startTime");
    }

    /**
     * Difficulty used for this session
     * @return difficulty
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getTargetNumber() {
        return targetNumber;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isGaveUp() {
        return gaveUp;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public int getAttemptsUsed() {
        return guesses.size();
    }

    public List<Integer> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }

    public List<AchievementType> getAchievements() {
        return Collections.unmodifiableList(achievements);
    }

    public void addGuess(int guess) {
        guesses.add(guess);
    }

    public void incrementHintsUsed() {
        hintsUsed++;
    }

    public void markWon() {
        won = true;
    }

    public void markGaveUp() {
        gaveUp = true;
    }

    public void addAchievement(AchievementType type) {
        if (!achievements.contains(type)) {
            achievements.add(type);
        }
    }

    public void end(Instant endTime) {
        this.endTime = Objects.requireNonNull(endTime, "endTime");
    }

    /**
     * Duration for this session in seconds
     * @return seconds or 0 if not ended yet
     */
    public long durationSeconds() {
        if (endTime == null) {
            return 0L;
        }
        return Duration.between(startTime, endTime).toSeconds();
    }
}

