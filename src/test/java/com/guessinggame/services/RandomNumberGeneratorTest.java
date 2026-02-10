package com.guessinggame.services;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomNumberGeneratorTest {

    @Test
    void nextIntInclusiveRespectsBounds() {
        RandomNumberGenerator rng = RandomNumberGenerator.seeded(123L);
        for (int i = 0; i < 100; i++) {
            int value = rng.nextIntInclusive(1, 10);
            assertTrue(value >= 1 && value <= 10);
        }
    }

    @Test
    void seededGeneratorIsDeterministic() {
        RandomNumberGenerator rng1 = RandomNumberGenerator.seeded(42L);
        RandomNumberGenerator rng2 = RandomNumberGenerator.seeded(42L);

        for (int i = 0; i < 20; i++) {
            assertEquals(rng1.nextIntInclusive(1, 100), rng2.nextIntInclusive(1, 100));
        }
    }

    @Test
    void defaultRandomWrapperUsesUnderlyingRandom() {
        // Mockito shows how to mock Random for predictable behaviour
        java.util.Random mockRandom = org.mockito.Mockito.mock(Random.class);
        org.mockito.Mockito.when(mockRandom.nextInt(10)).thenReturn(5);

        DefaultRandomNumberGenerator generator = new DefaultRandomNumberGenerator(mockRandom);
        int value = generator.nextIntInclusive(1, 10);

        assertEquals(6, value);
        org.mockito.Mockito.verify(mockRandom).nextInt(10);
    }
}

