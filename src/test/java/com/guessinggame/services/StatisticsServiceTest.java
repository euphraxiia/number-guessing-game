package com.guessinggame.services;

import com.guessinggame.models.Difficulty;
import com.guessinggame.models.GameSession;
import org.junit.jupiter.api.Test;

import java.util.OptionalDouble;

import java.time.Instant;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsServiceTest {

    @Test
    void calculatesWinRateAndAverages() {
        StatisticsService stats = new StatisticsService();

        GameSession win = new GameSession(Difficulty.EASY, 10, Difficulty.EASY.getMaxAttempts(), Instant.now());
        win.addGuess(5);
        win.addGuess(10);
        win.markWon();
        win.end(Instant.now().plusSeconds(5));

        GameSession loss = new GameSession(Difficulty.EASY, 10, Difficulty.EASY.getMaxAttempts(), Instant.now());
        loss.addGuess(1);
        loss.end(Instant.now().plusSeconds(10));

        stats.addSession(win);
        stats.addSession(loss);

        assertEquals(2, stats.gamesPlayed());
        assertEquals(1, stats.gamesWon());
        assertEquals(1, stats.gamesLost());

        assertTrue(stats.winRate() > 0.4 && stats.winRate() < 0.6);

        OptionalDouble avgAttempts = stats.averageAttemptsForWins();
        assertTrue(avgAttempts.isPresent());
        assertEquals(2.0, avgAttempts.getAsDouble());

        assertTrue(stats.medianAttemptsForWins() > 0.0);
    }
}

