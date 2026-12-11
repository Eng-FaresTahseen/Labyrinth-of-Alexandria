package com.alexu.cse223.labyrinth.domain.creation;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

/**
 * Decides whether a game can be won from its first turn, without ever losing a life (D28).
 *
 * <p>It replays the rules of {@code GameEngine.playTurn} on a copy of the world: the hero steps, the
 * cell takes effect (an enemy or a WELL costs a life, an EXIT wins, a LOOPHOLE teleports), then every
 * enemy takes one step through the level's own {@link EnemyMovementStrategy}. A breadth-first search over
 * every (hero cell, enemy cells) state looks for a way to the EXIT. Gems are ignored, because they can only
 * add lives. Losing a life puts everybody back at the start, so a winnable game never needs one.</p>
 *
 * <p>The search is exact only for a {@linkplain EnemyMovementStrategy#isDeterministic() deterministic}
 * strategy. If a strategy asks for a random number anyway, the checker gives up and answers
 * {@code true}, since it cannot prove the start is unwinnable.</p>
 */
public class SolvabilityChecker {

    /** Upper bound on explored states; a search this large means the hero has so much room that it is not worth it. */
    static final int MAX_STATES = 2_000_000;

    private static final RandomSource NO_RANDOMNESS = new RandomSource() {
        @Override
        public int nextInt(int bound) {
            throw new UnsupportedOperationException("random draw during solvability check");
        }

        @Override
        public double nextDouble() {
            throw new UnsupportedOperationException("random draw during solvability check");
        }
    };

    /** Creates a checker. */
    public SolvabilityChecker() {
    }

    /**
     * Tells whether the hero can walk from the ENTRANCE to an EXIT without losing a life.
     *
     * @param maze     the maze
     * @param enemies  the enemies at their starting cells, in the order the engine moves them
     * @param strategy the level's enemy movement strategy
     * @return true if a safe route to an EXIT exists (or the strategy is random, so none can be ruled out)
     */
    public boolean hasWinningRoute(Maze maze, List<Enemy> enemies, EnemyMovementStrategy strategy) {
        Objects.requireNonNull(maze, "maze");
        Objects.requireNonNull(enemies, "enemies");
        Objects.requireNonNull(strategy, "strategy");
        try {
            return search(maze, enemies, strategy).isPresent();
        } catch (UnsupportedOperationException randomDrawn) {
            return true;
        }
    }

    /**
     * Finds a shortest safe route from the ENTRANCE to an EXIT: the hero's moves, in order, that win the
     * game without losing a life.
     *
     * @param maze     the maze
     * @param enemies  the enemies at their starting cells, in the order the engine moves them
     * @param strategy the level's (deterministic) enemy movement strategy
     * @return the moves, or empty if there is no such route or the strategy draws random numbers
     */
    public Optional<List<Direction>> findWinningRoute(Maze maze, List<Enemy> enemies,
                                                      EnemyMovementStrategy strategy) {
        Objects.requireNonNull(maze, "maze");
        Objects.requireNonNull(enemies, "enemies");
        Objects.requireNonNull(strategy, "strategy");
        try {
            return search(maze, enemies, strategy);
        } catch (UnsupportedOperationException randomDrawn) {
            return Optional.empty();
        }
    }

    private Optional<List<Direction>> search(Maze maze, List<Enemy> enemies, EnemyMovementStrategy strategy) {
        Position[] start = new Position[enemies.size()];
        for (int i = 0; i < start.length; i++) {
            start[i] = enemies.get(i).position();
        }
        Queue<State> queue = new ArrayDeque<>();
        Set<State> seen = new HashSet<>();
        Map<State, State> cameFrom = new HashMap<>();
        Map<State, Direction> via = new HashMap<>();
        State first = new State(maze.entrance(), start, maze.width());
        queue.add(first);
        seen.add(first);

        while (!queue.isEmpty()) {
            if (seen.size() > MAX_STATES) {
                return Optional.empty();
            }
            State state = queue.remove();
            for (Direction direction : Direction.values()) {
                Position target = state.hero.step(direction);
                if (!maze.isInside(target) || maze.cellAt(target) == CellType.WALL) {
                    continue;
                }
                if (state.enemyAt(target)) {
                    continue; // walking into an enemy costs a life
                }
                Position heroCell = target;
                switch (maze.cellAt(target)) {
                    case EXIT:
                        return Optional.of(route(state, direction, cameFrom, via));
                    case WELL:
                        continue;
                    case LOOPHOLE:
                        heroCell = maze.loopholePartner(target);
                        break;
                    default:
                        break;
                }
                Position[] moved = moveEnemies(maze, strategy, heroCell, state.enemies);
                State next = new State(heroCell, moved, maze.width());
                if (next.enemyAt(heroCell)) {
                    continue; // an enemy walked onto the hero: a life is lost
                }
                if (seen.add(next)) {
                    cameFrom.put(next, state);
                    via.put(next, direction);
                    queue.add(next);
                }
            }
        }
        return Optional.empty();
    }

    private static List<Direction> route(State last, Direction finalMove, Map<State, State> cameFrom,
                                         Map<State, Direction> via) {
        List<Direction> moves = new ArrayList<>();
        moves.add(finalMove);
        for (State s = last; cameFrom.containsKey(s); s = cameFrom.get(s)) {
            moves.add(via.get(s));
        }
        Collections.reverse(moves);
        return List.copyOf(moves);
    }

    /** Same order and same occupancy rules as {@code GameEngine.moveEnemies}. */
    private static Position[] moveEnemies(Maze maze, EnemyMovementStrategy strategy, Position hero,
                                          Position[] current) {
        Position[] result = current.clone();
        Set<Position> occupied = new LinkedHashSet<>(Arrays.asList(result));
        for (int i = 0; i < result.length; i++) {
            occupied.remove(result[i]);
            Set<Position> others = Collections.unmodifiableSet(new LinkedHashSet<>(occupied));
            MovementContext context = new MovementContext(maze, hero, others, NO_RANDOMNESS);
            Position next = strategy.nextPosition(result[i], context);
            result[i] = next;
            occupied.add(next);
        }
        return result;
    }

    /** One world: where the hero and every enemy stand. */
    private static final class State {
        private final Position hero;
        private final Position[] enemies;
        private final int hash;

        State(Position hero, Position[] enemies, int width) {
            this.hero = hero;
            this.enemies = enemies;
            int h = hero.y() * width + hero.x();
            for (Position e : enemies) {
                h = h * 31 + (e.y() * width + e.x());
            }
            this.hash = h;
        }

        boolean enemyAt(Position p) {
            for (Position e : enemies) {
                if (e.equals(p)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof State s && hero.equals(s.hero) && Arrays.equals(enemies, s.enemies);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }
}
