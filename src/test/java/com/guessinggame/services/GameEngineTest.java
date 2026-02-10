package com.guessinggame.services;

import com.guessinggame.models.Player;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameEngineTest {

    @Test
    void runsSingleGameAndQuitsUsingMockedRandom() throws Exception {
        // Input:
        // main menu: 1 (play)
        // difficulty: 1 (easy)
        // guess: 10
        // play again: n
        // main menu: 4 (quit)
        // export stats: n
        String input = String.join(System.lineSeparator(),
                "1",   // main menu
                "1",   // difficulty
                "10",  // guess
                "n",   // play again
                "4",   // main menu quit
                "n"    // export stats
        ) + System.lineSeparator();

        Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()));

        RandomNumberGenerator rng = mock(RandomNumberGenerator.class);
        when(rng.nextIntInclusive(1, 50)).thenReturn(10);

        StatisticsService stats = new StatisticsService();
        Path tempLeaderboard = Files.createTempFile("leaderboard-engine", ".txt");
        LeaderboardService leaderboardService = new LeaderboardService(tempLeaderboard);
        Player player = new Player("Tester");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            GameEngine engine = new GameEngine(scanner, rng, stats, leaderboardService, player);
            engine.run();
        } finally {
            System.setOut(originalOut);
        }

        String output = out.toString();
        assertTrue(output.contains("Correct you got it in 1 guesses"));
    }
}

