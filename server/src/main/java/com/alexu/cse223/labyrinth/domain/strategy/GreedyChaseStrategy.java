package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;

import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Medium level: when the hero is within {@code sensingRadius} (Manhattan distance, inclusive)
 * the enemy steps to the legal neighbour closest to her; otherwise it wanders like
 * {@link RandomWalkStrategy}. "Greedy" because it ignores walls when judging distance, so it can
 * get stuck behind them.
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
@Component
public class GreedyChaseStrategy implements EnemyMovementStrategy {

    /** Level id used in requests and in {@code SessionConfig}. */
    public static final String LEVEL_ID = "medium";

    /** Sensing radius used by the no-argument constructor (the one Spring calls). */
    public static final int DEFAULT_SENSING_RADIUS = 5;

    private static final LevelDescriptor DESCRIPTOR = new LevelDescriptor(LEVEL_ID, "Medium", 3);

    private final int sensingRadius;
    private final RandomWalkStrategy fallback = new RandomWalkStrategy();

    /** Creates the strategy with {@link #DEFAULT_SENSING_RADIUS}. */
    public GreedyChaseStrategy() {
        this(DEFAULT_SENSING_RADIUS);
    }

    /**
     * Creates the strategy with a custom sensing radius.
     *
     * @param sensingRadius how far, in Manhattan distance, the enemy can sense the hero;
     *                      0 means only when standing on her cell
     * @throws IllegalArgumentException if {@code sensingRadius} is negative
     */
    public GreedyChaseStrategy(int sensingRadius) {
        if (sensingRadius < 0) {
            throw new IllegalArgumentException("sensingRadius must not be negative: " + sensingRadius);
        }
        this.sensingRadius = sensingRadius;
    }

    /**
     * Returns the "medium" descriptor: display name "Medium", 3 enemies.
     *
     * @return the "medium" descriptor: display name "Medium", 3 enemies
     */
    @Override
    public LevelDescriptor levelDescriptor() {
        return DESCRIPTOR;
    }

    /**
     * Returns the sensing radius in Manhattan distance.
     *
     * @return the sensing radius in Manhattan distance
     */
    public int sensingRadius() {
        return sensingRadius;
    }

    /**
     * If {@code from.manhattanTo(hero) <= sensingRadius}, returns the legal neighbour with the
     * smallest Manhattan distance to the hero (ties go to the first in the order UP, DOWN, LEFT,
     * RIGHT) and draws no random number. Otherwise delegates to a random walk. The hero is also
     * treated as out of sense while she stands on a cell no enemy may enter (the ENTRANCE or a
     * LOOPHOLE): the enemy then wanders instead of waiting next to her (D26).
     *
     * @param from the enemy's current position
     * @param ctx  the maze, hero position, cells of the other enemies and the random source
     * @return the chosen neighbour, or {@code from} when the enemy is blocked
     */
    @Override
    public Position nextPosition(Position from, MovementContext ctx) {
        Position hero = ctx.heroPosition();
        if (from.manhattanTo(hero) > sensingRadius || !ctx.heroIsHuntable()) {
            return fallback.nextPosition(from, ctx);
        }
        List<Position> legal = ctx.legalNeighbours(from);
        Position best = from;
        int bestDistance = Integer.MAX_VALUE;
        for (Position candidate : legal) {
            int distance = candidate.manhattanTo(hero);
            if (distance < bestDistance) { // strict: the first of equal candidates wins
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }
}
