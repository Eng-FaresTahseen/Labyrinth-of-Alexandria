package com.alexu.cse223.labyrinth.domain.strategy;

import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.NO_RANDOMNESS;
import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.boxedIn;
import static com.alexu.cse223.labyrinth.domain.strategy.StrategyTestSupport.ctx;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/** Tests of {@link ShortestPathChaseStrategy}. Owner: Role 3 (Strategies) · UML: diagram 06 */
class ShortestPathChaseStrategyTest {

    private final ShortestPathChaseStrategy strategy = new ShortestPathChaseStrategy(new AStarPathFinder());

    @Test
    void descriptor_isHardWithFourEnemies() {
        assertEquals(new LevelDescriptor("hard", "Hard", 4), strategy.levelDescriptor());
    }

    @Test
    void heroBeyondDetectionRange_enemyPatrolsInsteadOfChasing() {
        Maze maze = TestMazes.fromRows("corridor",
                "#############",
                "#S.........E#",
                "#############");
        Position from = new Position(5, 1);
        Position hero = new Position(9, 1); // 4 cells away
        // in range: hunts the hero, one step to the right
        assertEquals(new Position(6, 1), new ShortestPathChaseStrategy(new AStarPathFinder(), 4)
                .nextPosition(from, ctx(maze, hero, NO_RANDOMNESS)));
        // out of range: the fixed patrol rule decides (first free neighbour for this cell), not the hero
        assertEquals(new Position(4, 1), new ShortestPathChaseStrategy(new AStarPathFinder(), 3)
                .nextPosition(from, ctx(maze, hero, NO_RANDOMNESS)));
    }

    @Test
    void negativeDetectionRange_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ShortestPathChaseStrategy(new AStarPathFinder(), -1));
    }

    @Test
    void nullPathFinder_isRejected() {
        assertThrows(NullPointerException.class, () -> new ShortestPathChaseStrategy(null));
    }

    @Test
    void onFixedSeededMaze_movesAsExpected() {
        // the straight line to the hero is blocked by the wall at x = 3: the enemy must go round it
        Maze maze = TestMazes.fromRows("wall-gap",
                "########",
                "#..#..S#",
                "#..#...#",
                "#......#",
                "#E######");
        Position enemy = new Position(1, 1);
        Position hero = new Position(4, 1);
        // Both routes around the wall are equally short; the A* tie-break selects the rightward route.
        assertEquals(new Position(2, 1), strategy.nextPosition(enemy, ctx(maze, hero, NO_RANDOMNESS)));
    }

    @Test
    void followingTheStepsEventuallyReachesTheHero() {
        Maze maze = TestMazes.fromRows("wall-gap",
                "########",
                "#..#..S#",
                "#..#...#",
                "#......#",
                "#E######");
        Position enemy = new Position(1, 1);
        Position hero = new Position(4, 1);
        for (int turn = 0; turn < 7; turn++) {
            enemy = strategy.nextPosition(enemy, ctx(maze, hero, NO_RANDOMNESS));
        }
        assertEquals(hero, enemy, "the detour is 7 steps long");
    }

    @Test
    void adjacentHero_isCaught() {
        Maze maze = TestMazes.openRoom8x8();
        assertEquals(new Position(4, 3),
                strategy.nextPosition(new Position(3, 3), ctx(maze, new Position(4, 3), NO_RANDOMNESS)));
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
        Position enemy = new Position(7, 2);
        Position hero = new Position(1, 3);
        for (int i = 0; i < 40; i++) {
            Position next = strategy.nextPosition(enemy, ctx(maze, hero, NO_RANDOMNESS));
            assertEquals(CellType.FLOOR, maze.cellAt(next), "step " + i + " entered " + next);
            enemy = next;
        }
        assertEquals(hero, enemy);
    }

    @Test
    void isDeterministic() { // D28: the start of every Hard game can be checked for solvability
        assertTrue(strategy.isDeterministic());
    }

    @Test
    void heroOnEntrance_enemyPatrolsInsteadOfBesiegingIt() { // D26, D28
        Maze maze = TestMazes.openRoom8x8();
        Position entrance = maze.entrance(); // (1,1)
        Position nextToEntrance = new Position(2, 1);
        // the ENTRANCE is a safe cell: the hunter does not wait next to it, it patrols. Its free
        // neighbours in order UP, DOWN, LEFT, RIGHT are (2,2) and (3,1); the fixed rule picks (3,1).
        // NO_RANDOMNESS fails the test if the strategy draws a random number.
        assertEquals(new Position(3, 1),
                strategy.nextPosition(nextToEntrance, ctx(maze, entrance, NO_RANDOMNESS)));
    }

    @Test
    void heroOnLoophole_enemyPatrols() { // D26, D28
        Maze maze = TestMazes.fromRows("loophole-room",
                "########",
                "#S....L#",
                "#......#",
                "#L....E#",
                "########");
        Position hero = new Position(6, 1); // on a loophole
        assertEquals(new Position(5, 2),
                strategy.nextPosition(new Position(5, 1), ctx(maze, hero, NO_RANDOMNESS)));
    }

    @Test
    void unreachableHero_enemyPatrolsInsteadOfFreezing() {
        Maze maze = TestMazes.fromRows("walled-off",
                "#########",
                "#S.#....#",
                "#..#..E.#",
                "#########");
        Position from = new Position(5, 1);
        Position next = strategy.nextPosition(from, ctx(maze, new Position(2, 1), NO_RANDOMNESS));
        assertEquals(new Position(4, 1), next, "the fixed patrol rule picks the second free neighbour");
    }

    @Test
    void patrol_isRepeatable() {
        Maze maze = TestMazes.openRoom8x8();
        Position from = new Position(4, 4);
        Position first = strategy.nextPosition(from, ctx(maze, maze.entrance(), NO_RANDOMNESS));
        for (int i = 0; i < 10; i++) {
            assertEquals(first, strategy.nextPosition(from, ctx(maze, maze.entrance(), NO_RANDOMNESS)));
        }
    }

    @Test
    void blockedByAnotherEnemy_inACorridor_stepsBackInsteadOfFreezing() {
        Maze maze = TestMazes.fromRows("corridor",
                "#########",
                "#S......#",
                "#########");
        // hero at (7,1), enemy at (3,1), a friend stands on (4,1) in the one-cell-wide corridor:
        // no free path exists, so it patrols; its only legal neighbour is LEFT (2,1)
        Position from = new Position(3, 1);
        assertEquals(new Position(2, 1), strategy.nextPosition(from,
                ctx(maze, new Position(7, 1), NO_RANDOMNESS, new Position(4, 1))));
    }

    @Test
    void blockedByAnotherEnemy_inARoom_goesRoundIt() {
        Maze maze = TestMazes.openRoom8x8();
        // hero at (5,3), enemy at (3,3), a friend on (4,3): the free shortest path goes round it
        Position next = strategy.nextPosition(new Position(3, 3),
                ctx(maze, new Position(5, 3), NO_RANDOMNESS, new Position(4, 3)));
        assertEquals(1, next.manhattanTo(new Position(3, 3)));
        assertTrue(!next.equals(new Position(4, 3)) && maze.cellAt(next) == CellType.FLOOR);
    }

    @Test
    void staysPutWhenNoLegalNeighbour() {
        Position from = new Position(3, 2);
        assertEquals(from, strategy.nextPosition(from, ctx(boxedIn(), new Position(3, 4), NO_RANDOMNESS)));
    }

    @Test
    void heroOnTheEnemysOwnCell_staysPut() {
        Maze maze = TestMazes.openRoom8x8();
        Position p = new Position(3, 3);
        assertEquals(p, strategy.nextPosition(p, ctx(maze, p, NO_RANDOMNESS)));
    }

    @Test
    void everyStepGetsCloserOnAnOpenRoom() {
        Maze maze = TestMazes.openRoom8x8();
        Position enemy = new Position(6, 5);
        Position hero = new Position(2, 2);
        int before = enemy.manhattanTo(hero);
        Position next = strategy.nextPosition(enemy, ctx(maze, hero, NO_RANDOMNESS));
        assertTrue(next.manhattanTo(hero) < before);
    }
}
