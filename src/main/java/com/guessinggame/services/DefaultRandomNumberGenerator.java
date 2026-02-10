package com.guessinggame.services;

import java.util.Objects;
import java.util.Random;

final class DefaultRandomNumberGenerator implements RandomNumberGenerator {
    private final Random random;

    DefaultRandomNumberGenerator(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public int nextIntInclusive(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min cannot be bigger than max");
        }
        int bound = (max - min) + 1;
        return random.nextInt(bound) + min;
    }
}

