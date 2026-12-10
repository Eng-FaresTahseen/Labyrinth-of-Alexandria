package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;

import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Easy level: the enemy wanders blindly, choosing uniformly among its legal neighbours.
 * It is also the fallback of {@link GreedyChaseStrategy} when the hero is out of range.
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
@Component
public class RandomWalkStrategy implements EnemyMovementStrategy {

    /** Creates the RandomWalkStrategy with its default settings; it keeps no state outside its own fields. */
    public RandomWalkStrategy() {
    }

    /** Level id used in requests and in {@code SessionConfig}. */
    public static final String LEVEL_ID = "easy";

    private static final LevelDescriptor DESCRIPTOR = new LevelDescriptor(LEVEL_ID, "Easy", 2);

    /**
     * Returns the "easy" descriptor: display name "Easy", 2 enemies.
     *
     * @return the "easy" descriptor: display name "Easy", 2 enemies
     */
    @Override
    public LevelDescriptor levelDescriptor() {
        return DESCRIPTOR;
    }

    /**
     * Picks one legal neighbour uniformly at random. Draws exactly one number from
     * {@code ctx.random()} when at least one move exists, and none when the enemy is blocked,
     * so a seed replays identically.
     *
     * @param from the enemy's current position
     * @param ctx  the maze, hero position, cells of the other enemies and the random source
     * @return a FLOOR neighbour not held by another enemy, or {@code from} when none exists
     */
    @Override
    public Position nextPosition(Position from, MovementContext ctx) {
        List<Position> legal = ctx.legalNeighbours(from);
        if (legal.isEmpty()) {
            return from;
        }
        return legal.get(ctx.random().nextInt(legal.size()));
    }
}
