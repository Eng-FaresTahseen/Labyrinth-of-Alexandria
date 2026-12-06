package com.alexu.cse223.labyrinth.domain.model;

/**
 * Injected randomness. Never call Math.random(): use this.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public interface RandomSource {

    /** 
     * @param bound exclusive upper limit, must be positive
     * @return an int in [0, bound)
     * @throws IllegalArgumentException if bound is not positive@return a value in [0, bound)
     **/
    int nextInt(int bound);

    /** @return a value in [0, 1) */
    double nextDouble();
}
