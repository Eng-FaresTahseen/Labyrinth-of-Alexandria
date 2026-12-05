package com.alexu.cse223.labyrinth.testsupport;

import com.alexu.cse223.labyrinth.domain.model.RandomSource;

/**
 * Test double: returns the given numbers in order (cycling), so tests know every 'random' choice.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram —</p>
 */
public class FixedRandomSource implements RandomSource {

    private final double[] values;
    private int next;

    /** @param values numbers in [0, 1); nextInt(bound) uses (int) (value * bound) */
    public FixedRandomSource(double... values) {
        this.values = values.clone();
    }

    @Override
    public double nextDouble() {
        double v = values[next];
        next = (next + 1) % values.length;
        return v;
    }

    @Override
    public int nextInt(int bound) {
        return (int) (nextDouble() * bound);
    }
}
