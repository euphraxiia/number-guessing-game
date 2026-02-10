package com.guessinggame.utils;

import java.util.Objects;
import java.util.Scanner;

public final class InputValidator {
    private InputValidator() {
    }

    /**
     * Reads a non empty line from the scanner
     * @param scanner scanner
     * @param prompt prompt
     * @return non empty text
     */
    public static String readNonEmptyLine(Scanner scanner, String prompt) {
        Objects.requireNonNull(scanner, "scanner");
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
        } while (input.isEmpty());
        return input;
    }

    public static boolean isGiveUpCommand(String raw) {
        if (raw == null) {
            return false;
        }
        String t = raw.trim();
        return t.equalsIgnoreCase("g") || t.equalsIgnoreCase("give up") || t.equalsIgnoreCase("giveup");
    }

    public static boolean isHintCommand(String raw) {
        if (raw == null) {
            return false;
        }
        String t = raw.trim();
        return t.equalsIgnoreCase("h") || t.equalsIgnoreCase("hint");
    }

    /**
     * Reads an int within range using do while validation
     * @param scanner scanner
     * @param prompt prompt
     * @param min min
     * @param max max
     * @return valid int
     */
    public static int readIntInRange(Scanner scanner, String prompt, int min, int max) {
        Objects.requireNonNull(scanner, "scanner");
        Integer value = null;

        // Do while works well when we must ask at least once
        do {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            if (!isInteger(raw)) {
                System.out.println(ColoredConsole.red("Please enter a number"));
                continue;
            }
            int parsed = Integer.parseInt(raw);
            if (parsed < min || parsed > max) {
                System.out.println(ColoredConsole.red("Number must be between " + min + " and " + max));
                continue;
            }
            value = parsed;
        } while (value == null);

        return value;
    }

    public static boolean isInteger(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String t = raw.trim();
        int start = t.startsWith("-") ? 1 : 0;
        if (start == t.length()) {
            return false;
        }
        for (int i = start; i < t.length(); i++) {
            if (!Character.isDigit(t.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}

