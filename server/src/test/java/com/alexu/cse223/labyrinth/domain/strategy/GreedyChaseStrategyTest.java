package com.alexu.cse223.labyrinth.domain.strategy;

import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.NO_RANDOMNESS;
import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.boxedIn;
import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.ctx;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.testsupport.FixedRandomSource;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/** Tests of {@link GreedyChaseStrategy}. Owner: Role 3 (Strategies) · UML: diagram 06 */
class GreedyChaseStrategyTest {

    private final GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);

    @Test
    void descriptor_isMediumWithThreeEnemies() {
        assertEquals(new LevelDescriptor("medium", "Medium", 3), strategy.levelDescriptor());
    }

    @Test
    void defaultConstructor_usesRadiusFive() {
        assertEquals(5, new GreedyChaseStrategy().sensingRadius());
    }

    @Test
    void negativeRadius_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GreedyChaseStrategy(-1));
    }

    @Test
    void onFixedSeededMaze_movesAsExpected() {
        Maze maze = TestMazes.openRoom8x8();
        // hero in range (distance 3): the neighbour that minimises distance is UP (4,3); no random draw
        assertEquals(new Position(4, 3),
                strategy.nextPosition(new Position(4, 4), ctx(maze, new Position(4, 1), NO_RANDOMNESS)));
        // out of range: random walk over the legal neighbours DOWN (2,2) and RIGHT (3,1)
        Position far = new Position(2, 1);
        Position hero = new Position(6, 6);
        assertEquals(new Position(2, 2), strategy.nextPosition(far, ctx(maze, hero, new FixedRandomSource(0.0))));
        assertEquals(new Position(3, 1), strategy.nextPosition(far, ctx(maze, hero, new FixedRandomSource(0.99))));
    }

    @Test
    void tieBetweenNeighbours_goesToTheFirstInOrder() {
        Maze maze = TestMazes.openRoom8x8();
        // hero at (5,5), enemy at (3,3), radius 5: DOWN (3,4) and RIGHT (4,3) both have distance 3
        var greedy = new GreedyChaseStrategy(5);
        assertEquals(new Position(3, 4),
                greedy.nextPosition(new Position(3, 3), ctx(maze, new Position(5, 5), NO_RANDOMNESS)));
    }

    @Test
    void radiusIsInclusive() {
        Maze maze = TestMazes.openRoom8x8();
        Position from = new Position(2, 4);
        // distance exactly 3 (= radius): it hunts, so RIGHT, which lowers the distance
        assertEquals(new Position(3, 4), strategy.nextPosition(from, ctx(maze, new Position(5, 4), NO_RANDOMNESS)));
        // distance 4 = radius + 1: random; v = 0.0 picks UP (2,3) although the hero is to the east
        assertEquals(new Position(2, 3),
                strategy.nextPosition(from, ctx(maze, new Position(6, 4), new FixedRandomSource(0.0))));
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
        SeededRandomSource random = new SeededRandomSource(11);
        Position enemy = new Position(2, 2);
        Position hero = new Position(6, 3);
        for (int i = 0; i < 300; i++) {
            Position next = strategy.nextPosition(enemy, ctx(maze, hero, random));
            assertEquals(CellType.FLOOR, maze.cellAt(next), "step " + i + " entered " + next);
            enemy = next;
            if (i % 50 == 49) { // move the hero around so both branches are exercised
                hero = new Position(7 - (i / 50) % 3, 2);
            }
        }
    }

    @Test
    void canStepOntoTheHero() {
        Maze maze = TestMazes.openRoom8x8();
        assertEquals(new Position(4, 3),
                strategy.nextPosition(new Position(3, 3), ctx(maze, new Position(4, 3), NO_RANDOMNESS)));
    }

    @Test
    void staysPutWhenNoLegalNeighbour() {
        Position from = new Position(3, 2);
        // in range, so it hunts, but every neighbour is forbidden
        assertEquals(from, strategy.nextPosition(from, ctx(boxedIn(), new Position(3, 4), NO_RANDOMNESS)));
        // out of range with the sensing radius 0: random walk, still no move and no draw
        assertEquals(from, new GreedyChaseStrategy(0)
                .nextPosition(from, ctx(boxedIn(), new Position(3, 4), NO_RANDOMNESS)));
    }

    @Test
    void heroOnEntrance_inRange_enemyWandersInsteadOfWaiting() { // D26
        Maze maze = TestMazes.openRoom8x8();
        // the hero is 1 step away but on the ENTRANCE (1,1): random walk, not a greedy step
        Position from = new Position(2, 1);
        assertEquals(new Position(3, 1),
                strategy.nextPosition(from, ctx(maze, maze.entrance(), new FixedRandomSource(0.99))));
    }
}
