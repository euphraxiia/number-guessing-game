package com.guessinggame.services;

import com.guessinggame.models.AchievementType;
import com.guessinggame.models.Difficulty;
import com.guessinggame.models.Game;
import com.guessinggame.models.GameSession;
import com.guessinggame.models.GuessResult;
import com.guessinggame.models.LeaderboardEntry;
import com.guessinggame.models.Player;
import com.guessinggame.models.Proximity;
import com.guessinggame.utils.ColoredConsole;
import com.guessinggame.utils.InputValidator;
import com.guessinggame.utils.MenuDisplay;

import java.time.Instant;
import java.util.Scanner;

public final class GameEngine {
    private final Scanner scanner;
    private final RandomNumberGenerator rng;
    private final StatisticsService statisticsService;
    private final LeaderboardService leaderboardService;
    private final Player player;

    public GameEngine(Scanner scanner,
                      RandomNumberGenerator rng,
                      StatisticsService statisticsService,
                      LeaderboardService leaderboardService,
                      Player player) {
        this.scanner = scanner;
        this.rng = rng;
        this.statisticsService = statisticsService;
        this.leaderboardService = leaderboardService;
        this.player = player;
    }

    /**
     * Runs the menu loop for the program
     */
    public void run() {
        boolean running = true;

        // While loop suits a main menu that repeats until quit
        while (running) {
            int choice = MenuDisplay.promptMainMenu(scanner);
            switch (choice) {
                case 1 -> playLoop();
                case 2 -> showLeaderboard();
                case 3 -> showStatistics();
                case 4 -> running = false;
                default -> System.out.println(ColoredConsole.red("Invalid choice"));
            }
        }

        leaderboardService.save();
        System.out.println();
        System.out.println("Cheers " + player.getName() + " thanks for playing");
    }

    private void playLoop() {
        boolean playAgain = true;

        // This while loop demonstrates game continuation across sessions
        while (playAgain) {
            Difficulty difficulty = MenuDisplay.promptForDifficulty(scanner);
            playSingleGame(difficulty);
            playAgain = MenuDisplay.promptPlayAgain(scanner);
        }
    }

    private void playSingleGame(Difficulty difficulty) {
        int target = rng.nextIntInclusive(difficulty.getMin(), difficulty.getMax());
        Game game = new Game(difficulty, target);
        GameSession session = game.getSession();

        System.out.println();
        System.out.println("I picked a number between " + difficulty.getMin() + " and " + difficulty.getMax());
        System.out.println("You have " + difficulty.getMaxAttempts() + " attempts");
        System.out.println("Type " + ColoredConsole.yellow("H") + " for hint or " + ColoredConsole.yellow("G") + " to give up");
        System.out.println("Binary search idea says worst case you need " + game.optimalWorstCaseGuesses() + " guesses with perfect play");
        System.out.println();

        // For loop suits attempt counting because the number of attempts is fixed per difficulty
        for (int attempt = 1; attempt <= difficulty.getMaxAttempts(); attempt++) {
            System.out.println(progressBar(attempt - 1, difficulty.getMaxAttempts()));
            System.out.println("Attempt " + attempt + " of " + difficulty.getMaxAttempts());

            String raw;
            do {
                System.out.print("Your guess: ");
                raw = scanner.nextLine().trim();

                if (InputValidator.isHintCommand(raw)) {
                    handleHint(game);
                    raw = "";
                } else if (InputValidator.isGiveUpCommand(raw)) {
                    session.markGaveUp();
                    endSession(session, false);
                    player.recordLoss();
                    System.out.println(ColoredConsole.red("You gave up"));
                    System.out.println("The number was " + game.getTargetNumber());
                    afterGame(session);
                    return;
                } else if (!InputValidator.isInteger(raw)) {
                    System.out.println(ColoredConsole.red("Please enter a number or H or G"));
                    raw = "";
                }
            } while (raw.isEmpty());

            int guess = Integer.parseInt(raw);
            GuessResult result = game.makeGuess(guess);

            // Continue keeps the attempt count fair when guess is outside the range
            if (result == GuessResult.OUT_OF_RANGE) {
                System.out.println(ColoredConsole.red("Out of range " + difficulty.getMin() + " to " + difficulty.getMax()));
                attempt--;
                continue;
            }

            if (result == GuessResult.CORRECT) {
                session.markWon();
                endSession(session, true);
                player.recordWin();
                System.out.println(ColoredConsole.green(winArt()));
                System.out.println(ColoredConsole.green("Correct you got it in " + session.getAttemptsUsed() + " guesses"));

                leaderboardService.recordWin(difficulty, player.getName(), session.getAttemptsUsed(), session.durationSeconds());
                leaderboardService.save();

                awardAchievements(session);
                afterGame(session);
                return;
            }

            String hiLo = (result == GuessResult.TOO_LOW) ? "Too low" : "Too high";
            Proximity proximity = game.proximityForGuess(guess);
            System.out.println(ColoredConsole.yellow(hiLo + " and you are " + proximityLabel(proximity)));
        }

        endSession(session, false);
        player.recordLoss();
        System.out.println(ColoredConsole.red(lossArt()));
        System.out.println(ColoredConsole.red("No attempts left"));
        System.out.println("The number was " + game.getTargetNumber());
        afterGame(session);
    }

    private void handleHint(Game game) {
        if (!game.canUseHint()) {
            System.out.println(ColoredConsole.red("No hints left"));
            return;
        }

        game.useHint();
        int min = game.getDifficulty().getMin();
        int max = game.getDifficulty().getMax();
        int mid = (min + max) / 2;

        // Ternary operator keeps hint output compact
        String hint = game.getTargetNumber() <= mid ? "Try lower half first" : "Try upper half first";
        int left = game.getHintLimit() - game.getSession().getHintsUsed();
        System.out.println(ColoredConsole.cyan("Hint: " + hint + " | hints left: " + left));
    }

    private void endSession(GameSession session, boolean won) {
        session.end(Instant.now());
        if (won) {
            session.markWon();
        }
        statisticsService.addSession(session);
    }

    private void awardAchievements(GameSession session) {
        if (!session.isWon()) {
            return;
        }
        if (session.getAttemptsUsed() == 1) {
            session.addAchievement(AchievementType.FIRST_GUESS_WIN);
        }
        if (session.getMaxAttempts() - session.getAttemptsUsed() == 1) {
            session.addAchievement(AchievementType.WON_WITH_ONE_ATTEMPT_LEFT);
        }
        if (session.getHintsUsed() == 0) {
            session.addAchievement(AchievementType.WON_WITHOUT_HINTS);
        }
        if (player.getCurrentWinStreak() >= 3) {
            session.addAchievement(AchievementType.PERFECT_STREAK_3);
        }
    }

    private void afterGame(GameSession session) {
        System.out.println();
        System.out.println("Time: " + session.durationSeconds() + " seconds");
        System.out.println("Hints used: " + session.getHintsUsed() + " of " + Game.DEFAULT_HINT_LIMIT);

        if (!session.getAchievements().isEmpty()) {
            System.out.println();
            System.out.println(ColoredConsole.cyan("Achievements"));
            for (AchievementType a : session.getAchievements()) {
                System.out.println("- " + a);
            }
        }
    }

    private void showLeaderboard() {
        System.out.println();
        System.out.println(ColoredConsole.cyan("Leaderboard"));

        for (Difficulty difficulty : Difficulty.values()) {
            System.out.println();
            System.out.println(difficulty + " top " + LeaderboardService.MAX_ENTRIES);
            LeaderboardEntry[] board = leaderboardService.getBoard(difficulty);

            // For loop works for fixed top 10 display
            for (int i = 0; i < board.length; i++) {
                LeaderboardEntry entry = board[i];
                if (entry == null) {
                    // Break shows loop control when we hit the end of filled slots
                    break;
                }
                System.out.println((i + 1) + ") " + entry.getPlayerName()
                        + " | attempts: " + entry.getAttempts()
                        + " | time: " + entry.getSeconds() + "s"
                        + " | " + entry.getDateTime());
            }
        }
    }

    private void showStatistics() {
        System.out.println();
        System.out.println(ColoredConsole.cyan("Statistics dashboard"));
        System.out.println("Player: " + player.getName());
        System.out.println("Games played: " + statisticsService.gamesPlayed());
        System.out.println("Won: " + statisticsService.gamesWon() + " | Lost: " + statisticsService.gamesLost());
        System.out.printf("Win rate: %.1f%%%n", statisticsService.winRate() * 100.0);
        System.out.println("Best streak: " + player.getBestWinStreak());

        statisticsService.averageAttemptsForWins().ifPresentOrElse(
                avg -> System.out.printf("Average attempts (wins): %.2f%n", avg),
                () -> System.out.println("Average attempts (wins): n/a")
        );
        statisticsService.averageSecondsForWins().ifPresentOrElse(
                avg -> System.out.printf("Average time (wins): %.2f seconds%n", avg),
                () -> System.out.println("Average time (wins): n/a")
        );
        System.out.printf("Median attempts (wins): %.2f%n", statisticsService.medianAttemptsForWins());

        System.out.println();
        String export = InputValidator.readNonEmptyLine(scanner, "Export history to CSV (y/n): ");
        if (export.equalsIgnoreCase("y") || export.equalsIgnoreCase("yes")) {
            statisticsService.exportHistoryToCsv(java.nio.file.Path.of("game-history.csv"));
            System.out.println(ColoredConsole.green("Saved game-history.csv"));
        }
    }

    private String proximityLabel(Proximity proximity) {
        return switch (proximity) {
            case VERY_CLOSE -> "very close";
            case CLOSE -> "close";
            case FAR -> "far";
            case VERY_FAR -> "very far";
            case EXACT -> "exact";
        };
    }

    private String progressBar(int completed, int total) {
        int width = 20;
        int filled = (int) Math.round(((double) completed / (double) total) * width);
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < width; i++) {
            sb.append(i < filled ? "#" : "-");
        }
        sb.append("]");
        return sb.toString();
    }

    private String winArt() {
        return """
                 __   __
                 \\ \\ / /
                  \\ V /  You win
                   \\_/
                """;
    }

    private String lossArt() {
        return """
                 ____
                / __ \\
               | |  | |  Game over
               | |  | |
               | |__| |
                \\____/
                """;
    }
}

