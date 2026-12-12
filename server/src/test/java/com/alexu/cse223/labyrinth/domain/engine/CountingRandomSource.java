package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.testsupport.FixedRandomSource;

/**
 * Test double for the engine tests: replays fixed numbers like {@link FixedRandomSource} and also
 * counts how often each method was called, so a test can prove the exact random-draw contract
 * (for example "one nextDouble() and no nextInt()") or that a rejected move drew nothing at all.
 *
 * <p>Owner: Role 2 (Engine), test helper of this package only</p>
 */
final class CountingRandomSource implements RandomSource {

    private final FixedRandomSource delegate;
    private int doubleCalls;
    private int intCalls;

    /** @param values numbers in [0, 1) returned in order (cycling); nextInt(b) uses (int) (value * b) */
    CountingRandomSource(double... values) {
        this.delegate = new FixedRandomSource(values);
    }

    @Override
    public int nextInt(int bound) {
        intCalls++;
        return delegate.nextInt(bound);
    }

    @Override
    public double nextDouble() {
        doubleCalls++;
        return delegate.nextDouble();
    }

    /** @return how many times nextDouble() was called */
    int doubleCalls() {
        return doubleCalls;
    }

    /** @return how many times nextInt(bound) was called */
    int intCalls() {
        return intCalls;
    }

    /** @return the number of draws of any kind */
    int totalCalls() {
        return doubleCalls + intCalls;
    }
}
