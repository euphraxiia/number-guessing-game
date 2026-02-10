package com.guessinggame.models;

import java.util.Objects;

public final class Player {
    private final String name;
    private int currentWinStreak;
    private int bestWinStreak;

    public Player(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    /**
     * Player display name
     * @return name
     */
    public String getName() {
        return name;
    }

    /**
     * Current win streak in this run of the program
     * @return streak
     */
    public int getCurrentWinStreak() {
        return currentWinStreak;
    }

    /**
     * Best win streak in this run of the program
     * @return streak
     */
    public int getBestWinStreak() {
        return bestWinStreak;
    }

    public void recordWin() {
        currentWinStreak++;
        if (currentWinStreak > bestWinStreak) {
            bestWinStreak = currentWinStreak;
        }
    }

    public void recordLoss() {
        currentWinStreak = 0;
    }
}

