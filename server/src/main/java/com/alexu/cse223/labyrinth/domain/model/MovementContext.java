package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Read-only input of a strategy. legalNeighbours(): FLOOR only, not occupied by another enemy (D2).
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 * 
 * @param maze         the game's own maze copy
 * @param heroPosition where the hero stands now
 * @param occupied     positions of the <em>other</em> enemies; never contains the moving enemy's
 *                     own cell and never the hero's cell
 * @param random       the game's random source
 */
public record MovementContext(Maze maze, Position heroPosition, Set<Position> occupied, RandomSource random) {
	/**
     * Rejects null components so a strategy never has to check them.
     *
     * @throws NullPointerException if any component is null
     */
    public MovementContext {
        Objects.requireNonNull(maze, "maze");
        Objects.requireNonNull(heroPosition, "heroPosition");
        Objects.requireNonNull(occupied, "occupied");
        Objects.requireNonNull(random, "random");
    }

    /**
     * Lists the cells an enemy standing on {@code from} may step to, in the fixed order
     * UP, DOWN, LEFT, RIGHT. A neighbour is legal when it is inside the grid, is a FLOOR cell
     * (D2: never WALL, WELL, LOOPHOLE, ENTRANCE or EXIT), and is not in {@code occupied}.
     * The hero's cell is legal: that is how an enemy catches her.
     *
     * @param from the enemy's current position
     * @return a new list in that fixed order; empty when the enemy is blocked
     */
    public List<Position> legalNeighbours(Position from) {
        List<Position> legal = new ArrayList<>(Direction.values().length);
        for (Direction d : Direction.values()) { // declaration order: UP, DOWN, LEFT, RIGHT
            Position next = from.step(d);
            if (maze.isInside(next)
                    && maze.cellAt(next) == CellType.FLOOR
                    && !occupied.contains(next)) {
                legal.add(next);
            }
        }
        return legal;
    }
}
