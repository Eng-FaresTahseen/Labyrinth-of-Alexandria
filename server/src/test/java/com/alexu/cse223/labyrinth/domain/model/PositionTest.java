package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PositionTest {

    private static final Position CENTRE = new Position(3, 2);

    @ParameterizedTest
    @CsvSource({
        "UP,    3, 1",   // y grows downwards, so UP is y - 1
        "DOWN,  3, 3",
        "LEFT,  2, 2",
        "RIGHT, 4, 2"
    })
    void step_movesOneCellInEachDirection(Direction d, int expectedX, int expectedY) {
        assertEquals(new Position(expectedX, expectedY), CENTRE.step(d));
    }

    @Test
    void step_doesNotModifyOriginal() {
        CENTRE.step(Direction.UP);
        assertEquals(new Position(3, 2), CENTRE);
    }

    @Test
    void step_doesNotCheckBounds() {
        assertEquals(new Position(-1, 0), new Position(0, 0).step(Direction.LEFT));
        assertEquals(new Position(0, -1), new Position(0, 0).step(Direction.UP));
    }

    @Test
    void manhattan_isSymmetric() {
        var a = new Position(1, 1);
        var b = new Position(4, 5);
        assertEquals(7, a.manhattanTo(b));
        assertEquals(7, b.manhattanTo(a));
    }

    @Test
    void manhattan_isZeroForSamePosition() {
        assertEquals(0, CENTRE.manhattanTo(new Position(3, 2)));
    }

    @Test
    void equalPositions_areOneElementInASet() {
        Set<Position> set = new HashSet<>();
        set.add(new Position(1, 2));
        set.add(new Position(1, 2));
        assertEquals(1, set.size());
        assertTrue(set.contains(new Position(1, 2)));
    }
}