package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeededRandomSourceTest {

    @Test
    void sameSeed_givesSameSequence() {
        RandomSource a = new SeededRandomSource(42);
        RandomSource b = new SeededRandomSource(42);
        for (int i = 0; i < 20; i++) {
            assertEquals(a.nextInt(100), b.nextInt(100));
            assertEquals(a.nextDouble(), b.nextDouble());
        }
    }

    @Test
    void differentSeeds_giveDifferentSequences() {
        RandomSource a = new SeededRandomSource(1);
        RandomSource b = new SeededRandomSource(2);
        boolean anyDifference = false;
        for (int i = 0; i < 20; i++) {
            if (a.nextInt(1_000_000) != b.nextInt(1_000_000)) {
                anyDifference = true;
            }
        }
        assertTrue(anyDifference);
    }

    @Test
    void nextInt_staysInsideBound() {
        RandomSource r = new SeededRandomSource(7);
        for (int i = 0; i < 200; i++) {
            int v = r.nextInt(5);
            assertTrue(v >= 0 && v < 5, "value out of range: " + v);
        }
    }

    @Test
    void nextInt_rejectsNonPositiveBound() {
        RandomSource r = new SeededRandomSource(1);
        assertThrows(IllegalArgumentException.class, () -> r.nextInt(0));
        assertThrows(IllegalArgumentException.class, () -> r.nextInt(-3));
    }

    @Test
    void nextDouble_isInZeroToOne() {
        RandomSource r = new SeededRandomSource(9);
        for (int i = 0; i < 200; i++) {
            double v = r.nextDouble();
            assertTrue(v >= 0.0 && v < 1.0, "value out of range: " + v);
        }
    }
}