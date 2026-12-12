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
import java.util.PriorityQueue;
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
 * enemy takes one step through the level's own {@link EnemyMovementStrategy}. An A* search (guided by the distance to the nearest EXIT with the enemies ignored) over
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
        return hasWinningRoute(maze, enemies, strategy, MAX_STATES);
    }

    /**
     * Like {@link #hasWinningRoute(Maze, List, EnemyMovementStrategy)} but gives up (answers false) once the
     * search has seen {@code maxStates} states. The limit counts states, not time, so the answer is the same on
     * every machine and for every run.
     *
     * @param maze      the maze
     * @param enemies   the enemies at their starting cells
     * @param strategy  the level's enemy movement strategy
     * @param maxStates the most states to explore before giving up
     * @return true if a safe route to an EXIT was found (or the strategy is random)
     */
    public boolean hasWinningRoute(Maze maze, List<Enemy> enemies, EnemyMovementStrategy strategy,
                                   int maxStates) {
        Objects.requireNonNull(maze, "maze");
        Objects.requireNonNull(enemies, "enemies");
        Objects.requireNonNull(strategy, "strategy");
        try {
            return search(maze, enemies, strategy, maxStates).isPresent();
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
            return search(maze, enemies, strategy, MAX_STATES);
        } catch (UnsupportedOperationException randomDrawn) {
            return Optional.empty();
        }
    }

    private Optional<List<Direction>> search(Maze maze, List<Enemy> enemies, EnemyMovementStrategy strategy,
                                             int maxStates) {
        int[] hero = heroDistances(maze);
        Position[] start = new Position[enemies.size()];
        for (int i = 0; i < start.length; i++) {
            start[i] = enemies.get(i).position();
        }
        int width = maze.width();
        PriorityQueue<Entry> open = new PriorityQueue<>();
        Map<State, Integer> best = new HashMap<>();
        Set<State> closed = new HashSet<>();
        Map<State, State> cameFrom = new HashMap<>();
        Map<State, Direction> via = new HashMap<>();
        State first = new State(maze.entrance(), start, width);
        long order = 0;
        best.put(first, 0);
        int h0 = hero[first.hero.y() * width + first.hero.x()];
        if (h0 == UNREACHABLE) {
            return Optional.empty(); // not even reachable with every enemy removed
        }
        open.add(new Entry(first, 0, h0, order++));

        int bestLength = Integer.MAX_VALUE;
        State bestState = null;
        Direction bestMove = null;

        while (!open.isEmpty()) {
            if (best.size() > maxStates) {
                return Optional.empty();
            }
            Entry entry = open.poll();
            if (entry.f() >= bestLength) {
                break; // nothing left can beat the exit already found
            }
            State state = entry.state;
            if (!closed.add(state)) {
                continue; // stale entry
            }
            int g = entry.g;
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
                        if (g + 1 < bestLength) {
                            bestLength = g + 1;
                            bestState = state;
                            bestMove = direction;
                        }
                        continue;
                    case WELL:
                        continue;
                    case LOOPHOLE:
                        heroCell = maze.loopholePartner(target);
                        break;
                    default:
                        break;
                }
                int h = hero[heroCell.y() * width + heroCell.x()];
                if (h == UNREACHABLE) {
                    continue; // can never reach an exit from there
                }
                Position[] moved = moveEnemies(maze, strategy, heroCell, state.enemies);
                State next = new State(heroCell, moved, width);
                if (next.enemyAt(heroCell)) {
                    continue; // an enemy walked onto the hero: a life is lost
                }
                int cost = g + 1;
                Integer known = best.get(next);
                if (known == null || cost < known) {
                    best.put(next, cost);
                    cameFrom.put(next, state);
                    via.put(next, direction);
                    open.add(new Entry(next, cost, h, order++));
                }
            }
        }
        if (bestState == null) {
            return Optional.empty();
        }
        return Optional.of(route(bestState, bestMove, cameFrom, via));
    }

    private static final int UNREACHABLE = Integer.MAX_VALUE;

    /**
     * Heuristic table: for every cell, the fewest hero moves to an EXIT when no enemy exists
     * (wells and walls are never entered, loopholes teleport). Enemies can only make the real route
     * longer, so this never overestimates, and it is consistent, so A* stays exact.
     */
    private static int[] heroDistances(Maze maze) {
        int w = maze.width();
        int h = maze.height();
        int[] dist = new int[w * h];
        Arrays.fill(dist, UNREACHABLE);
        List<List<Integer>> reverse = new ArrayList<>(w * h);
        for (int i = 0; i < w * h; i++) {
            reverse.add(new ArrayList<>(0));
        }
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Position from = new Position(x, y);
                CellType type = maze.cellAt(from);
                if (type == CellType.WALL || type == CellType.WELL) {
                    continue; // the hero never stands on these (she may stand on a LOOPHOLE after a teleport)
                }
                int id = y * w + x;
                for (Direction d : Direction.values()) {
                    Position t = from.step(d);
                    if (!maze.isInside(t)) {
                        continue;
                    }
                    CellType tt = maze.cellAt(t);
                    if (tt == CellType.EXIT) {
                        if (dist[id] == UNREACHABLE) {
                            dist[id] = 1;
                            queue.add(id);
                        }
                    } else if (tt != CellType.WALL && tt != CellType.WELL) {
                        Position land = tt == CellType.LOOPHOLE ? maze.loopholePartner(t) : t;
                        reverse.get(land.y() * w + land.x()).add(id);
                    }
                }
            }
        }
        while (!queue.isEmpty()) {
            int id = queue.remove();
            for (int pred : reverse.get(id)) {
                if (dist[pred] == UNREACHABLE) {
                    dist[pred] = dist[id] + 1;
                    queue.add(pred);
                }
            }
        }
        return dist;
    }

    /** An open-list entry: a state, its cost so far and the estimated cost still to go. */
    private record Entry(State state, int g, int h, long order) implements Comparable<Entry> {
        int f() {
            return g + h;
        }

        @Override
        public int compareTo(Entry o) {
            int byF = Integer.compare(f(), o.f());
            if (byF != 0) {
                return byF;
            }
            int byH = Integer.compare(h, o.h);
            return byH != 0 ? byH : Long.compare(order, o.order);
        }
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
