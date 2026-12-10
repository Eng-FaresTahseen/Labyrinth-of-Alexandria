package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Hard level: the enemy hunts the hero through the maze. Every turn it recomputes a BFS shortest
 * path over FLOOR cells (plus the hero's own cell) and takes the first step. It never uses
 * randomness.
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
@Component
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    /** Level id used in requests and in {@code SessionConfig}. */
    public static final String LEVEL_ID = "hard";

    private static final LevelDescriptor DESCRIPTOR = new LevelDescriptor(LEVEL_ID, "Hard", 4);

    private final BfsPathFinder pathFinder;

    /**
     * Creates a new {@code ShortestPathChaseStrategy}.
     *
     * @param pathFinder the BFS implementation to use; must not be null
     * @throws NullPointerException if {@code pathFinder} is null
     */
    public ShortestPathChaseStrategy(BfsPathFinder pathFinder) {
        this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder");
    }

    /**
     * Returns the "hard" descriptor: display name "Hard", 4 enemies.
     *
     * @return the "hard" descriptor: display name "Hard", 4 enemies
     */
    @Override
    public LevelDescriptor levelDescriptor() {
        return DESCRIPTOR;
    }

    /**
     * Runs a BFS from {@code from} to the hero's cell through FLOOR cells and the hero's cell,
     * then steps to the second cell of the path if that step is legal (FLOOR and not held by
     * another enemy). The enemy stays put when no path exists, when the hero is already on its
     * own cell, or when the step is blocked. In particular, when the hero stands on the
     * ENTRANCE (which is not FLOOR) the enemy walks up to the cell next to it and waits there.
     *
     * @param from the enemy's current position
     * @param ctx  the maze, hero position and cells of the other enemies
     * @return the next cell on the shortest path, or {@code from}
     */
    @Override
    public Position nextPosition(Position from, MovementContext ctx) {
        Position hero = ctx.heroPosition();
        List<Position> path = pathFinder.shortestPath(ctx.maze(), from, hero,
                p -> p.equals(hero) || ctx.maze().cellAt(p) == CellType.FLOOR);
        if (path.size() < 2) {
            return from;
        }
        Position step = path.get(1);
        return ctx.legalNeighbours(from).contains(step) ? step : from;
    }
}
