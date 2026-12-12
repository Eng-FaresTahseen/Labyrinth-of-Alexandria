package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Read-only input of a strategy. legalNeighbours(): FLOOR only, not occupied by another enemy (D2);
 * heroIsHuntable(): false while the hero stands on a cell enemies cannot enter (D26).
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
            if (isEnemyGround(next) && !occupied.contains(next)) {
                legal.add(next);
            }
        }
        return legal;
    }

    /**
     * Tells whether an enemy may ever stand on {@code p}, ignoring where the other enemies are.
     * Only FLOOR cells inside the grid qualify (D2): WALL, WELL, LOOPHOLE, ENTRANCE and EXIT never do.
     *
     * @param p the cell to test; may lie outside the grid (then the answer is {@code false})
     * @return {@code true} if {@code p} is a FLOOR cell inside the maze
     * @throws NullPointerException if {@code p} is null
     */
    public boolean isEnemyGround(Position p) {
        return maze.isInside(p) && maze.cellAt(p) == CellType.FLOOR;
    }

    /**
     * Tells whether the hero can be caught where she stands now. She is out of reach while she
     * stands on a cell no enemy may enter: the ENTRANCE (where she respawns) or a LOOPHOLE she has
     * just arrived on. Chasing strategies wander instead of hunting her then, so the enemies do not
     * besiege the safe cell and trap her on it (D26).
     *
     * @return {@code true} if the hero stands on a FLOOR cell
     */
    public boolean heroIsHuntable() {
        return isEnemyGround(heroPosition);
    }
}
