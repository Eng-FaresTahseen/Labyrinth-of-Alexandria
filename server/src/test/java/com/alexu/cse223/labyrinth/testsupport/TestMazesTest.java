package com.alexu.cse223.labyrinth.testsupport;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestMazesTest {

    @Test
    void corridorWithWell_hasEntranceWellAndExit() {
        Maze m = TestMazes.corridorWithWell();
        assertEquals(new Position(1, 1), m.entrance());
        assertEquals(CellType.WELL, m.cellAt(new Position(4, 1)));
        assertEquals(List.of(new Position(6, 1)), m.exits());
    }

    @Test
    void withLoopholePair_worksFromBothEnds() {
        Maze m = TestMazes.withLoopholePair();
        assertEquals(new Position(5, 1), m.loopholePartner(new Position(3, 1)));
        assertEquals(new Position(3, 1), m.loopholePartner(new Position(5, 1)));
    }

    @Test
    void openRoom8x8_hasThirtyFourFloorCells() {
        Maze m = TestMazes.openRoom8x8();
        assertEquals(8, m.width());
        assertEquals(8, m.height());
        assertEquals(34, m.freeFloorCells().size());
    }

    @Test
    void exitNextToEntrance_isOneStepAway() {
        Maze m = TestMazes.exitNextToEntrance();
        assertEquals(1, m.entrance().manhattanTo(m.exits().get(0)));
    }

    @Test
    void eachCallReturnsANewMaze() {
        assertNotSame(TestMazes.openRoom8x8(), TestMazes.openRoom8x8());
    }

    @Test
    void fromRows_rejectsLonelyLoophole() {
        assertThrows(IllegalArgumentException.class,
                () -> TestMazes.fromRows("bad", "####", "#SL#", "####"));
    }

    @Test
    void fromRows_rejectsThreeLoopholes() {
        assertThrows(IllegalArgumentException.class,
                () -> TestMazes.fromRows("bad", "#####", "#SLLL", "#####"));
    }

    @Test
    void fromRows_rejectsUnknownCharacter() {
        assertThrows(IllegalArgumentException.class,
                () -> TestMazes.fromRows("bad", "###", "#?#", "###"));
    }
}
