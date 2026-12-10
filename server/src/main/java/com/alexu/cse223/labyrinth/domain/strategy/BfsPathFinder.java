package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.function.Predicate;

import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Breadth-first shortest path on the maze grid; shared by {@link ShortestPathChaseStrategy}
 * (enemies) and {@code MazeValidator} (exit reachability).
 *
 * <p>The finder is stateless, so one instance can serve every game and every thread. Neighbours
 * are always explored in the fixed order UP, DOWN, LEFT, RIGHT, so the same input always gives
 * the same path (needed for seeded replay).</p>
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
@Component
public class BfsPathFinder {

    /** Creates the BfsPathFinder with its default settings; it keeps no state outside its own fields. */
    public BfsPathFinder() {
    }

    /**
     * Finds a shortest path that may cross any cell that is not a WALL (the rule the hero
     * follows, and the one {@code MazeValidator} needs).
     *
     * @param maze the maze to search; must not be null
     * @param from the start cell
     * @param to   the target cell
     * @return the path including both {@code from} and {@code to}, or an empty list when
     *         {@code to} cannot be reached or either cell lies outside the grid
     * @throws NullPointerException if any argument is null
     */
    public List<Position> shortestPath(Maze maze, Position from, Position to) {
        Objects.requireNonNull(maze, "maze");
        return shortestPath(maze, from, to, maze::isWalkable);
    }

    /**
     * Finds a shortest path where every cell entered after {@code from} (including
     * {@code to}) must satisfy {@code passable}. {@code from} itself is never tested, because
     * the searcher already stands there. Among equally short paths the one found first with
     * the neighbour order UP, DOWN, LEFT, RIGHT wins.
     *
     * @param maze     the maze to search; must not be null
     * @param from     the start cell
     * @param to       the target cell
     * @param passable decides whether a cell may be entered; it is only called with cells inside
     *                 the grid
     * @return the path including both {@code from} and {@code to} ({@code [from]} when they are
     *         equal), or an empty list when {@code to} is unreachable, is not passable, or either
     *         cell lies outside the grid
     * @throws NullPointerException if any argument is null
     */
    public List<Position> shortestPath(Maze maze, Position from, Position to,
                                       Predicate<Position> passable) {
        Objects.requireNonNull(maze, "maze");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(passable, "passable");
        if (!maze.isInside(from) || !maze.isInside(to)) {
            return List.of();
        }

        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Position> previous = new HashMap<>();
        queue.add(from);
        previous.put(from, null);

        while (!queue.isEmpty()) {
            Position current = queue.remove();
            if (current.equals(to)) {
                return rebuild(previous, to);
            }
            for (Direction d : Direction.values()) {
                Position next = current.step(d);
                if (maze.isInside(next) && !previous.containsKey(next) && passable.test(next)) {
                    previous.put(next, current);
                    queue.add(next);
                }
            }
        }
        return List.of();
    }

    private static List<Position> rebuild(Map<Position, Position> previous, Position to) {
        List<Position> path = new ArrayList<>();
        for (Position step = to; step != null; step = previous.get(step)) {
            path.add(step);
        }
        Collections.reverse(path);
        return path;
    }
}
