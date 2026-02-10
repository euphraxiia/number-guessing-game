package com.guessinggame.models;

import com.guessinggame.exceptions.InvalidRangeException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @Test
    void makesCorrectGuessAndTracksAttempts() {
        Game game = new Game(Difficulty.EASY, 10, 3);
        assertEquals(GuessResult.CORRECT, game.makeGuess(10));
        assertEquals(1, game.getSession().getAttemptsUsed());
        assertTrue(game.hasAttemptsLeft());
        assertTrue(game.attemptsRemaining() > 0);
    }

    @Test
    void outOfRangeGuessDoesNotConsumeAttempt() {
        Game game = new Game(Difficulty.EASY, 10, 3);
        assertEquals(GuessResult.OUT_OF_RANGE, game.makeGuess(1000));
        assertEquals(0, game.getSession().getAttemptsUsed());
    }

    @Test
    void invalidTargetThrows() {
        InvalidRangeException ex = assertThrows(InvalidRangeException.class, () -> new Game(Difficulty.EASY, 1000));
        assertEquals("Target must be inside the difficulty range", ex.getMessage());
    }

    @Test
    void proximityUsesBinarySearchIdea() {
        Game game = new Game(Difficulty.MEDIUM, 50, 3);
        assertEquals(Proximity.EXACT, game.proximityForGuess(50));
        assertTrue(game.optimalWorstCaseGuesses() > 0);
    }
}

