package com.guessinggame.models;

import com.guessinggame.exceptions.InvalidRangeException;

import java.time.Instant;
import java.util.Objects;

public final class Game {
    public static final int DEFAULT_HINT_LIMIT = 3;

    private final Difficulty difficulty;
    private final int targetNumber;
    private final int hintLimit;
    private final GameSession session;

    public Game(Difficulty difficulty, int targetNumber) {
        this(difficulty, targetNumber, DEFAULT_HINT_LIMIT);
    }

    public Game(Difficulty difficulty, int targetNumber, int hintLimit) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.targetNumber = targetNumber;
        this.hintLimit = hintLimit;

        if (difficulty.getMin() > difficulty.getMax()) {
            throw new InvalidRangeException("Min cannot be bigger than max");
        }
        if (targetNumber < difficulty.getMin() || targetNumber > difficulty.getMax()) {
            throw new InvalidRangeException("Target must be inside the difficulty range");
        }
        if (hintLimit < 0) {
            throw new IllegalArgumentException("hintLimit must be 0 or bigger");
        }

        this.session = new GameSession(difficulty, targetNumber, difficulty.getMaxAttempts(), Instant.now());
    }

    /**
     * Current game session data
     * @return session
     */
    public GameSession getSession() {
        return session;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getTargetNumber() {
        return targetNumber;
    }

    public int getHintLimit() {
        return hintLimit;
    }

    public boolean canUseHint() {
        return session.getHintsUsed() < hintLimit;
    }

    public void useHint() {
        if (!canUseHint()) {
            return;
        }
        session.incrementHintsUsed();
    }

    public GuessResult makeGuess(int guess) {
        // This check shows edge case handling before we waste an attempt
        if (guess < difficulty.getMin() || guess > difficulty.getMax()) {
            return GuessResult.OUT_OF_RANGE;
        }

        session.addGuess(guess);

        if (guess == targetNumber) {
            return GuessResult.CORRECT;
        }

        return guess < targetNumber ? GuessResult.TOO_LOW : GuessResult.TOO_HIGH;
    }

    public int attemptsRemaining() {
        return difficulty.getMaxAttempts() - session.getAttemptsUsed();
    }

    public boolean hasAttemptsLeft() {
        return session.getAttemptsUsed() < difficulty.getMaxAttempts();
    }

    /**
     * Optimal worst case guesses using binary search idea
     * @return max guesses for an optimal strategy
     */
    public int optimalWorstCaseGuesses() {
        int size = difficulty.rangeSize();
        int guesses = 0;
        int remaining = size;

        // This loop demonstrates the binary search idea without doing full search
        while (remaining > 0) {
            guesses++;
            remaining = remaining / 2;
        }
        return guesses;
    }

    public int distanceFromTarget(int guess) {
        return Math.abs(targetNumber - guess);
    }

    public Proximity proximityForGuess(int guess) {
        int range = difficulty.rangeSize();
        int diff = distanceFromTarget(guess);

        // Thresholds scale with difficulty range
        double ratio = (double) diff / (double) range;
        if (ratio == 0.0) {
            return Proximity.EXACT;
        }
        if (ratio <= 0.02) {
            return Proximity.VERY_CLOSE;
        }
        if (ratio <= 0.07) {
            return Proximity.CLOSE;
        }
        if (ratio <= 0.20) {
            return Proximity.FAR;
        }
        return Proximity.VERY_FAR;
    }
}

