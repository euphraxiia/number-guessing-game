package com.guessinggame.utils;

import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputValidatorTest {

    @Test
    void isIntegerHandlesValidAndInvalid() {
        assertTrue(InputValidator.isInteger("10"));
        assertTrue(InputValidator.isInteger("-5"));
        assertFalse(InputValidator.isInteger(""));
        assertFalse(InputValidator.isInteger("abc"));
        assertFalse(InputValidator.isInteger("-"));
    }

    @Test
    void readIntInRangeLoopsUntilValid() {
        String input = "abc\n-1\n5\n";
        Scanner scanner = new Scanner(input);

        int value = InputValidator.readIntInRange(scanner, "Enter: ", 1, 10);
        assertEquals(5, value);
    }

    @Test
    void giveUpAndHintCommandsAreRecognised() {
        assertTrue(InputValidator.isGiveUpCommand("g"));
        assertTrue(InputValidator.isGiveUpCommand("give up"));
        assertTrue(InputValidator.isHintCommand("h"));
        assertTrue(InputValidator.isHintCommand("hint"));
        assertFalse(InputValidator.isGiveUpCommand("x"));
        assertFalse(InputValidator.isHintCommand("x"));
    }
}

