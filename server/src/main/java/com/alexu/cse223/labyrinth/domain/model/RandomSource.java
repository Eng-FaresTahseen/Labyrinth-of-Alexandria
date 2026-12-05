package com.alexu.cse223.labyrinth.domain.model;

/**
 * Injected randomness. Never call Math.random(): use this.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public interface RandomSource {

    /** @return a value in [0, bound) */
    int nextInt(int bound);

    /** @return a value in [0, 1) */
    double nextDouble();
}
