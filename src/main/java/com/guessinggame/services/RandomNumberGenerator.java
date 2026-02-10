package com.guessinggame.services;

import java.util.Random;

public interface RandomNumberGenerator {
    /**
     * Random number between min and max inclusive
     * @param min minimum value
     * @param max maximum value
     * @return random int in range
     */
    int nextIntInclusive(int min, int max);

    static RandomNumberGenerator defaultGenerator() {
        return new DefaultRandomNumberGenerator(new Random());
    }

    static RandomNumberGenerator seeded(long seed) {
        return new DefaultRandomNumberGenerator(new Random(seed));
    }
}

