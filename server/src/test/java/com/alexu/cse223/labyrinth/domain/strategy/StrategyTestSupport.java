package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.Set;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

/** Helpers shared by the strategy tests (package-private, Role 3 only). */
final class StrategyTestSupport {

    private StrategyTestSupport() {
    }

    /** A random source that fails the test if a strategy draws a number it should not need. */
    static final RandomSource NO_RANDOMNESS = new RandomSource() {
        @Override
        public int nextInt(int bound) {
            throw new AssertionError("this strategy must not use randomness here");
        }

        @Override
        public double nextDouble() {
            throw new AssertionError("this strategy must not use randomness here");
        }
    };

    static MovementContext ctx(Maze maze, Position hero, RandomSource random, Position... otherEnemies) {
        return new MovementContext(maze, hero, Set.of(otherEnemies), random);
    }

    /**
     * An enemy at (3,2) whose four neighbours are WELL (up), ENTRANCE (down), LOOPHOLE (left) and
     * EXIT (right): no legal move exists. The second loophole is at (1,4); (3,4) is FLOOR.
     */
    static Maze boxedIn() {
        return com.alexu.cse223.labyrinth.testsupport.TestMazes.fromRows("boxed-in",
                "#######",
                "###O###",
                "##L.E##",
                "###S###",
                "#L....#",
                "#######");
    }
}
