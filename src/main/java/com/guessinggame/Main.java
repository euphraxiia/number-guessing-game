package com.guessinggame;

import com.guessinggame.models.Player;
import com.guessinggame.services.GameEngine;
import com.guessinggame.services.LeaderboardService;
import com.guessinggame.services.RandomNumberGenerator;
import com.guessinggame.services.StatisticsService;
import com.guessinggame.utils.MenuDisplay;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    /**
     * Entry point for the console application
     * @param args ignored
     */
    public static void main(String[] args) {
        MenuDisplay.clearScreen();
        MenuDisplay.printWelcome();

        try (Scanner scanner = new Scanner(System.in)) {
            String name = MenuDisplay.promptForPlayerName(scanner);
            Player player = new Player(name);

            Path leaderboardPath = Path.of("leaderboard.txt");

            StatisticsService statisticsService = new StatisticsService();
            LeaderboardService leaderboardService = new LeaderboardService(leaderboardPath);
            leaderboardService.load();

            RandomNumberGenerator rng = RandomNumberGenerator.defaultGenerator();

            GameEngine engine = new GameEngine(scanner, rng, statisticsService, leaderboardService, player);
            engine.run();
        }
    }
}

