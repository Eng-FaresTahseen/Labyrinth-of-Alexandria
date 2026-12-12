package com.alexu.cse223.labyrinth.domain.strategy;

import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.NO_RANDOMNESS;
import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.boxedIn;
import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.ctx;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.testsupport.FixedRandomSource;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/** Tests of {@link RandomWalkStrategy}. Owner: Role 3 (Strategies) · UML: diagram 06 */
class RandomWalkStrategyTest {

    private final RandomWalkStrategy strategy = new RandomWalkStrategy();

    @Test
    void descriptor_isEasyWithTwoEnemies() {
        assertEquals(new LevelDescriptor("easy", "Easy", 2), strategy.levelDescriptor());
    }

    @Test
    void onFixedSeededMaze_movesAsExpected() {
        Maze maze = TestMazes.openRoom8x8();
        Position from = new Position(3, 3);
        Position hero = new Position(6, 5);
        // legal order: UP (3,2), DOWN (3,4), LEFT (2,3), RIGHT (4,3); nextInt(4) = (int) (v * 4)
        assertEquals(new Position(3, 2), strategy.nextPosition(from, ctx(maze, hero, new FixedRandomSource(0.0))));
        assertEquals(new Position(3, 4), strategy.nextPosition(from, ctx(maze, hero, new FixedRandomSource(0.3))));
        assertEquals(new Position(2, 3), strategy.nextPosition(from, ctx(maze, hero, new FixedRandomSource(0.6))));
        assertEquals(new Position(4, 3), strategy.nextPosition(from, ctx(maze, hero, new FixedRandomSource(0.99))));
    }

    @Test
    void ignoresOccupiedCells_andPicksAmongTheRest() {
        Maze maze = TestMazes.openRoom8x8();
        // UP is taken by another enemy, so the legal list is DOWN, LEFT, RIGHT
        var context = ctx(maze, new Position(6, 5), new FixedRandomSource(0.0), new Position(3, 2));
        assertEquals(new Position(3, 4), strategy.nextPosition(new Position(3, 3), context));
    }

    @Test
    void neverEntersWallWellLoopholeEntranceExit() {
        Maze maze = TestMazes.fromRows("hazards",
                "#########",
                "#S.O.L..#",
                "#...#...#",
                "#.O.....#",
                "#..L..E.#",
                "#########");
        SeededRandomSource random = new SeededRandomSource(42);
        Position hero = new Position(7, 4);
        Position enemy = new Position(2, 2);
        for (int i = 0; i < 500; i++) {
            Position next = strategy.nextPosition(enemy, ctx(maze, hero, random));
            assertEquals(CellType.FLOOR, maze.cellAt(next), "step " + i + " entered " + next);
            assertEquals(1, enemy.manhattanTo(next), "an enemy moves exactly one cell");
            enemy = next;
        }
    }

    @Test
    void staysPutWhenNoLegalNeighbour() {
        Position from = new Position(3, 2);
        assertEquals(from, strategy.nextPosition(from, ctx(boxedIn(), new Position(3, 4), NO_RANDOMNESS)));
    }

    @Test
    void staysPutWhenEveryNeighbourIsOccupied() {
        Maze maze = TestMazes.fromRows("pocket",
                "#####",
                "#S..#",
                "#.#.#",
                "#####");
        Position from = new Position(2, 1);
        // neighbours of (2,1): (2,0) wall, (2,2) wall, (1,1) entrance, (3,1) floor held by a friend
        assertEquals(from, strategy.nextPosition(from,
                ctx(maze, new Position(3, 2), NO_RANDOMNESS, new Position(3, 1))));
    }

    @Test
    void sameSeed_replaysTheSameWalk() {
        Maze maze = TestMazes.openRoom8x8();
        assertEquals(walk(maze, 7), walk(maze, 7));
    }

    private String walk(Maze maze, long seed) {
        SeededRandomSource random = new SeededRandomSource(seed);
        Position p = new Position(3, 3);
        StringBuilder trail = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            p = strategy.nextPosition(p, ctx(maze, new Position(6, 5), random));
            trail.append(p).append(';');
        }
        return trail.toString();
    }
}
