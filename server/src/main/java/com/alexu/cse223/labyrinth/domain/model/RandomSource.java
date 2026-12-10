package com.alexu.cse223.labyrinth.domain.model;

/**
 * Injected randomness. Never call Math.random(): use this.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public interface RandomSource {

	/**
	 * Returns a random integer between 0 (inclusive) and {@code bound} (exclusive).
	 *
	 * @param bound exclusive upper limit; must be positive
	 * @return an integer in [0, bound)
	 * @throws IllegalArgumentException if {@code bound} is not positive
	 */
    int nextInt(int bound);

    /**
     * Returns a value in [0, 1).
     *
     * @return a value in [0, 1)
     */
    double nextDouble();
}
