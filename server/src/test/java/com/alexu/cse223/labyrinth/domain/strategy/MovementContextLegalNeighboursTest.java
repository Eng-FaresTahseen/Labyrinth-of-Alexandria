package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.testsupport.FixedRandomSource;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/**
 * Tests of {@code MovementContext.legalNeighbours} (the part owned by Role 3).
 * Kept in the strategy test package so Role 1's test files stay untouched.
 */
class MovementContextLegalNeighboursTest {

    private static MovementContext ctx(Maze maze, Position hero, Set<Position> occupied) {
        return new MovementContext(maze, hero, occupied, new FixedRandomSource(0.0));
    }

    @Test
    void order_isUpDownLeftRight() {
        var c = ctx(TestMazes.openRoom8x8(), new Position(6, 6), Set.of());
        assertEquals(List.of(new Position(3, 2), new Position(3, 4), new Position(2, 3), new Position(4, 3)),
                c.legalNeighbours(new Position(3, 3)));
    }

    @Test
    void excludesWallWellLoopholeEntranceAndExit() {
        var c = ctx(StrategyTestSupport.boxedIn(), new Position(3, 4), Set.of());
        assertTrue(c.legalNeighbours(new Position(3, 2)).isEmpty());
    }

    @Test
    void excludesOffGridCells() {
        var c = ctx(TestMazes.fromRows("edge", "..#", "..#", "S.E"), new Position(1, 1), Set.of());
        // (0,0) is a corner: UP and LEFT fall off the grid
        assertEquals(List.of(new Position(0, 1), new Position(1, 0)), c.legalNeighbours(new Position(0, 0)));
    }

    @Test
    void excludesCellsOfOtherEnemies() {
        var c = ctx(TestMazes.openRoom8x8(), new Position(6, 6), Set.of(new Position(3, 2), new Position(4, 3)));
        assertEquals(List.of(new Position(3, 4), new Position(2, 3)), c.legalNeighbours(new Position(3, 3)));
    }

    @Test
    void includesTheHeroCell() {
        var c = ctx(TestMazes.openRoom8x8(), new Position(4, 3), Set.of());
        assertTrue(c.legalNeighbours(new Position(3, 3)).contains(new Position(4, 3)));
    }

    @Test
    void returnsAFreshListEachCall() {
        var c = ctx(TestMazes.openRoom8x8(), new Position(6, 6), Set.of());
        List<Position> first = c.legalNeighbours(new Position(3, 3));
        assertNotSame(first, c.legalNeighbours(new Position(3, 3)));
        first.clear(); // callers may modify it freely
        assertEquals(4, c.legalNeighbours(new Position(3, 3)).size());
    }

    @Test
    void nullComponents_areRejected() {
        Maze maze = TestMazes.openRoom8x8();
        Position p = new Position(1, 1);
        var r = new FixedRandomSource(0.0);
        assertThrows(NullPointerException.class, () -> new MovementContext(null, p, Set.of(), r));
        assertThrows(NullPointerException.class, () -> new MovementContext(maze, null, Set.of(), r));
        assertThrows(NullPointerException.class, () -> new MovementContext(maze, p, null, r));
        assertThrows(NullPointerException.class, () -> new MovementContext(maze, p, Set.of(), null));
    }
}
