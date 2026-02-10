package com.guessinggame.models;

/**
 * Difficulty settings for the game
 */
public enum Difficulty {
    EASY(1, 50, 10),
    MEDIUM(1, 100, 7),
    HARD(1, 500, 10),
    EXPERT(1, 1000, 12);

    private final int min;
    private final int max;
    private final int maxAttempts;

    Difficulty(int min, int max, int maxAttempts) {
        this.min = min;
        this.max = max;
        this.maxAttempts = maxAttempts;
    }

    /**
     * Minimum possible target number
     * @return min
     */
    public int getMin() {
        return min;
    }

    /**
     * Maximum possible target number
     * @return max
     */
    public int getMax() {
        return max;
    }

    /**
     * Attempt limit for this difficulty
     * @return max attempts
     */
    public int getMaxAttempts() {
        return maxAttempts;
    }

    /**
     * Total size of the range including both ends
     * @return range size
     */
    public int rangeSize() {
        return (max - min) + 1;
    }
}

