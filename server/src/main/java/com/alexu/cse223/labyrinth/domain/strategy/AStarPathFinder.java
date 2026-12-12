package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * A* shortest path on the maze grid with the Manhattan distance as heuristic. Used by
 * {@link ShortestPathChaseStrategy} so that hunters explore far fewer cells than a plain breadth-first search.
 *
 * <p>Every step costs 1 and the Manhattan distance never overestimates, so the path is as short as one found by
 * a breadth-first search. Ties are broken by the order cells were discovered (neighbours UP, DOWN, LEFT, RIGHT),
 * so the same input always gives the same path (needed for seeded replay).</p>
 */
@Component
public class AStarPathFinder {

    /** Creates a stateless path finder. */
    public AStarPathFinder() {
    }

    /**
     * Finds a shortest path that may cross any walkable cell.
     *
     * @param maze the maze; must not be null
     * @param from the start cell
     * @param to   the target cell
     * @return the path including both ends, or an empty list when unreachable
     */
    public List<Position> shortestPath(Maze maze, Position from, Position to) {
        Objects.requireNonNull(maze, "maze");
        return shortestPath(maze, from, to, maze::isWalkable);
    }

    /**
     * Finds a shortest path where every cell entered after {@code from} (including {@code to})
     * must satisfy {@code passable}.
     *
     * @param maze     the maze; must not be null
     * @param from     the start cell
     * @param to       the target cell
     * @param passable decides whether a cell may be entered
     * @return the path including both ends ({@code [from]} if equal), or an empty list when
     *         {@code to} is unreachable or either cell lies outside the grid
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

        int w = maze.width();
        int cells = w * maze.height();
        int[] g = new int[cells];
        Arrays.fill(g, Integer.MAX_VALUE);
        int[] previous = new int[cells];
        long[] heap = new long[Math.max(16, cells)];
        int size = 0;
        int goal = to.y() * w + to.x();
        int start = from.y() * w + from.x();
        int order = 0;
        g[start] = 0;
        previous[start] = -1;
        size = push(heap, size, key(from.manhattanTo(to), from.manhattanTo(to), order++, start));

        while (size > 0) {
            long top = heap[0];
            size = pop(heap, size);
            int id = (int) (top & 0xFFFF);
            int cost = g[id];
            int h = (int) ((top >>> 32) & 0xFFFF);
            if ((int) (top >>> 48) != cost + h) {
                continue; // stale entry: a cheaper way to this cell was found later
            }
            if (id == goal) {
                return rebuild(previous, goal, w);
            }
            Position pos = new Position(id % w, id / w);
            for (Direction d : Direction.values()) {
                Position next = pos.step(d);
                if (!maze.isInside(next) || !passable.test(next)) {
                    continue;
                }
                int nid = next.y() * w + next.x();
                if (cost + 1 < g[nid]) {
                    g[nid] = cost + 1;
                    previous[nid] = id;
                    if (size == heap.length) {
                        heap = Arrays.copyOf(heap, size * 2);
                    }
                    int nh = next.manhattanTo(to);
                    size = push(heap, size, key(cost + 1 + nh, nh, order++, nid));
                }
            }
        }
        return List.of();
    }

    /** Packs f (16 bits), h (16 bits), discovery order (16 bits) and cell id (16 bits) so that smaller sorts first. */
    private static long key(int f, int h, int order, int id) {
        return ((long) f << 48) | ((long) h << 32) | ((long) (order & 0xFFFF) << 16) | id;
    }

    private static int push(long[] heap, int size, long value) {
        int i = size;
        while (i > 0) {
            int parent = (i - 1) >>> 1;
            if (heap[parent] <= value) {
                break;
            }
            heap[i] = heap[parent];
            i = parent;
        }
        heap[i] = value;
        return size + 1;
    }

    private static int pop(long[] heap, int size) {
        size--;
        long last = heap[size];
        int i = 0;
        while (true) {
            int child = 2 * i + 1;
            if (child >= size) {
                break;
            }
            if (child + 1 < size && heap[child + 1] < heap[child]) {
                child++;
            }
            if (heap[child] >= last) {
                break;
            }
            heap[i] = heap[child];
            i = child;
        }
        if (size > 0) {
            heap[i] = last;
        }
        return size;
    }

    private static List<Position> rebuild(int[] previous, int goal, int w) {
        List<Position> path = new ArrayList<>();
        for (int id = goal; id != -1; id = previous[id]) {
            path.add(new Position(id % w, id / w));
        }
        Collections.reverse(path);
        return path;
    }
}
