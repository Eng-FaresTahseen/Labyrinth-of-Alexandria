package com.alexu.cse223.labyrinth.domain.model;

import java.util.Random;

/**
 * RandomSource backed by java.util.Random built from the game's seed.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public class SeededRandomSource implements RandomSource {

    private final Random random;

    /**
     * Creates a new {@code SeededRandomSource}.
     *
     * @param seed the seed; two instances built with the same seed produce the same sequence
     */
    public SeededRandomSource(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }

    @Override
    public double nextDouble() {
        return random.nextDouble();
    }
}
