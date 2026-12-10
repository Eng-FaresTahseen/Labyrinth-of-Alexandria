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

    private final ShortestPathChaseStrategy strategy = new ShortestPathChaseStrategy(new BfsPathFinder());

    @Test
    void descriptor_isHardWithFourEnemies() {
        assertEquals(new LevelDescriptor("hard", "Hard", 4), strategy.levelDescriptor());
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
        // greedy would try RIGHT into the wall side; BFS goes DOWN along the shortest detour
        assertEquals(new Position(1, 2), strategy.nextPosition(enemy, ctx(maze, hero, NO_RANDOMNESS)));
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
    void heroOnEntrance_enemyWaitsNextToIt() {
        Maze maze = TestMazes.openRoom8x8();
        Position entrance = maze.entrance(); // (1,1)
        Position enemy = new Position(5, 5);
        for (int i = 0; i < 20; i++) {
            enemy = strategy.nextPosition(enemy, ctx(maze, entrance, NO_RANDOMNESS));
        }
        assertEquals(1, enemy.manhattanTo(entrance), "it ends up next to the ENTRANCE...");
        assertEquals(enemy, strategy.nextPosition(enemy, ctx(maze, entrance, NO_RANDOMNESS)),
                "...and stays there, because the ENTRANCE is not FLOOR");
    }

    @Test
    void unreachableHero_enemyStaysPut() {
        Maze maze = TestMazes.fromRows("walled-off",
                "#########",
                "#S.#....#",
                "#..#..E.#",
                "#########");
        Position from = new Position(5, 1);
        assertEquals(from, strategy.nextPosition(from, ctx(maze, new Position(2, 1), NO_RANDOMNESS)));
    }

    @Test
    void blockedByAnotherEnemy_staysPut() {
        Maze maze = TestMazes.fromRows("corridor",
                "#########",
                "#S......#",
                "#########");
        // hero at (7,1), enemy at (3,1), a friend stands on (4,1) in the one-cell-wide corridor
        Position from = new Position(3, 1);
        assertEquals(from, strategy.nextPosition(from,
                ctx(maze, new Position(7, 1), NO_RANDOMNESS, new Position(4, 1))));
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
