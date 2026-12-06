package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionsTest {

    @Test
    void invalidMaze_keepsItsMessage() {
        InvalidMazeException e = new InvalidMazeException("exactly one ENTRANCE required");
        assertEquals("exactly one ENTRANCE required", e.getMessage());
        assertInstanceOf(RuntimeException.class, e);
    }

    @Test
    void illegalMove_keepsItsMessage() {
        IllegalMoveException e = new IllegalMoveException("wall at (2,1)");
        assertEquals("wall at (2,1)", e.getMessage());
        assertInstanceOf(RuntimeException.class, e);
    }

    @Test
    void gameFinished_putsTheGameIdInTheMessage() {
        GameFinishedException e = new GameFinishedException("g1");
        assertEquals("Game already finished: g1", e.getMessage());
        assertInstanceOf(RuntimeException.class, e);
    }

    @Test
    void unknownMaze_putsTheMazeIdInTheMessage() {
        UnknownMazeException e = new UnknownMazeException("nowhere");
        assertEquals("Unknown maze: nowhere", e.getMessage());
        assertInstanceOf(RuntimeException.class, e);
    }

    @Test
    void unknownLevel_putsTheLevelIdInTheMessage() {
        UnknownLevelException e = new UnknownLevelException("nightmare");
        assertEquals("Unknown level: nightmare", e.getMessage());
        assertInstanceOf(RuntimeException.class, e);
    }
}