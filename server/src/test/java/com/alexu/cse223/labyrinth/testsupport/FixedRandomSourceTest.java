package com.alexu.cse223.labyrinth.testsupport;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FixedRandomSourceTest {

    @Test
    void nextDouble_returnsValuesInOrder() {
        var r = new FixedRandomSource(0.05, 0.9);
        assertEquals(0.05, r.nextDouble());
        assertEquals(0.9, r.nextDouble());
    }

    @Test
    void nextDouble_cyclesWhenValuesRunOut() {
        var r = new FixedRandomSource(0.1, 0.2);
        r.nextDouble();
        r.nextDouble();
        assertEquals(0.1, r.nextDouble());
    }

    @Test
    void nextInt_scalesValueByBound() {
        var r = new FixedRandomSource(0.5, 0.0, 0.99);
        assertEquals(2, r.nextInt(4));
        assertEquals(0, r.nextInt(4));
        assertEquals(3, r.nextInt(4));
    }

    @Test
    void nextInt_andNextDouble_shareOneSequence() {
        var r = new FixedRandomSource(0.05, 0.5);
        assertEquals(0.05, r.nextDouble());
        assertEquals(5, r.nextInt(10));
    }
}