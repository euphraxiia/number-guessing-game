package com.guessinggame.utils;

import com.guessinggame.models.Difficulty;

import java.util.Scanner;

public final class MenuDisplay {
    private MenuDisplay() {
    }

    public static void clearScreen() {
        // This keeps console output tidy on most terminals
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void printWelcome() {
        System.out.println(ColoredConsole.cyan("""
                 _   _                 _                  ____                      
                | \\ | | ___  _   _  __| | ___  _ __      / ___| __ _ _ __ ___   ___
                |  \\| |/ _ \\| | | |/ _` |/ _ \\| '__|____| |  _ / _` | '_ ` _ \\ / _ \\
                | |\\  | (_) | |_| | (_| | (_) | | |_____| |_| | (_| | | | | | |  __/
                |_| \\_|\\___/ \\__,_|\\__,_|\\___/|_|        \\____|\\__,_|_| |_| |_|\\___|
                """));
        System.out.println("Welcome to the Number Guessing Game");
        System.out.println();
    }

    public static String promptForPlayerName(Scanner scanner) {
        System.out.println("Please enter your name");
        return InputValidator.readNonEmptyLine(scanner, "> ");
    }

    public static Difficulty promptForDifficulty(Scanner scanner) {
        while (true) {
            System.out.println();
            System.out.println("Select difficulty");
            System.out.println("1) Easy   (1-50,   10 attempts)");
            System.out.println("2) Medium (1-100,   7 attempts)");
            System.out.println("3) Hard   (1-500,  10 attempts)");
            System.out.println("4) Expert (1-1000, 12 attempts)");
            System.out.println();

            int choice = InputValidator.readIntInRange(scanner, "Choice (1-4): ", 1, 4);
            // Switch makes menu navigation clear
            switch (choice) {
                case 1 -> {
                    return Difficulty.EASY;
                }
                case 2 -> {
                    return Difficulty.MEDIUM;
                }
                case 3 -> {
                    return Difficulty.HARD;
                }
                case 4 -> {
                    return Difficulty.EXPERT;
                }
                default -> System.out.println(ColoredConsole.red("Invalid choice"));
            }
        }
    }

    public static int promptMainMenu(Scanner scanner) {
        System.out.println();
        System.out.println("Main menu");
        System.out.println("1) Play a new game");
        System.out.println("2) View leaderboard");
        System.out.println("3) View statistics");
        System.out.println("4) Quit");
        System.out.println();
        return InputValidator.readIntInRange(scanner, "Choice (1-4): ", 1, 4);
    }

    public static boolean promptPlayAgain(Scanner scanner) {
        System.out.println();
        String answer = InputValidator.readNonEmptyLine(scanner, "Play again (y/n): ");
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }
}

