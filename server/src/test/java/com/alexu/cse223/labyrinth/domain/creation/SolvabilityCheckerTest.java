package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.strategy.AStarPathFinder;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/** Tests of {@link SolvabilityChecker} (D28). */
class SolvabilityCheckerTest {

    private final SolvabilityChecker checker = new SolvabilityChecker();
    private final EnemyMovementStrategy hard = new ShortestPathChaseStrategy(new AStarPathFinder());

    @Test
    void emptyCorridorToTheExit_isWinnable() {
        Maze maze = TestMazes.fromRows("corridor",
                "########",
                "#S....E#",
                "########");
        List<Direction> route = checker.findWinningRoute(maze, List.of(), hard).orElseThrow();
        assertEquals(5, route.size());
        assertTrue(route.stream().allMatch(d -> d == Direction.RIGHT));
    }

    @Test
    void aHunterInTheOnlyCorridor_makesTheGameUnwinnable() {
        Maze maze = TestMazes.fromRows("corridor",
                "##########",
                "#S.....E##",
                "##########");
        // the hunter comes straight at the hero in a one-cell-wide corridor: they must meet
        List<Enemy> enemies = List.of(new Enemy(0, new Position(6, 1)));
        assertFalse(checker.hasWinningRoute(maze, enemies, hard));
    }

    @Test
    void aHunterInARoom_canBeDodgedOrOutrun() {
        Maze maze = TestMazes.fromRows("room",
                "###########",
                "#S........#",
                "#.........#",
                "#........E#",
                "###########");
        List<Enemy> enemies = List.of(new Enemy(0, new Position(1, 3)));
        assertTrue(checker.hasWinningRoute(maze, enemies, hard));
    }

    @Test
    void aWellOnTheOnlyRoute_makesTheGameUnwinnable() {
        Maze maze = TestMazes.fromRows("well",
                "#######",
                "#S.O.E#",
                "#######");
        assertFalse(checker.hasWinningRoute(maze, List.of(), hard));
    }

    @Test
    void aRandomStrategy_cannotBeProvenUnwinnable() {
        EnemyMovementStrategy random = new EnemyMovementStrategy() {
            @Override
            public LevelDescriptor levelDescriptor() {
                return new LevelDescriptor("random", "Random", 2);
            }

            @Override
            public Position nextPosition(Position from, MovementContext ctx) {
                ctx.random().nextInt(2); // draws a random number: the checker must give up, not guess
                return from;
            }
        };
        Maze maze = TestMazes.fromRows("corridor",
                "##########",
                "#S.....E##",
                "##########");
        List<Enemy> enemies = List.of(new Enemy(0, new Position(6, 1)));
        assertTrue(checker.hasWinningRoute(maze, enemies, random));
        assertTrue(checker.findWinningRoute(maze, enemies, random).isEmpty());
    }
}
