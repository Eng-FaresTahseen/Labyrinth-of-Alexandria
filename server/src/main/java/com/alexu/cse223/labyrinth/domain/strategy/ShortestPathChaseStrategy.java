package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Hard level: the enemy hunts the hero through the maze. Every turn it recomputes a BFS shortest
 * path over free FLOOR cells to the hero and takes the first step. When the hero cannot be
 * reached (she is on a safe cell, or in a part of the maze the enemy cannot enter) it wanders
 * instead of freezing (D26).
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
@Component
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    /** Level id used in requests and in {@code SessionConfig}. */
    public static final String LEVEL_ID = "hard";

    private static final LevelDescriptor DESCRIPTOR = new LevelDescriptor(LEVEL_ID, "Hard", 4);

    private final BfsPathFinder pathFinder;
    private final RandomWalkStrategy wander = new RandomWalkStrategy();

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
     * Takes the first step of a BFS shortest path to the hero, recomputed on every call.
     *
     * <ol>
     *   <li>If the hero already stands on this enemy's cell the enemy stays put (no random draw).</li>
     *   <li>If the hero is out of reach (she stands on the ENTRANCE or a LOOPHOLE, which no enemy
     *       may enter, see {@link MovementContext#heroIsHuntable()}), the enemy wanders like the
     *       Easy level. This is what stops four hunters from besieging the ENTRANCE and trapping
     *       the hero there after every respawn (D26).</li>
     *   <li>Otherwise it searches a path over free FLOOR cells, treating the other enemies as
     *       obstacles, so a hunter goes round a blocked friend instead of freezing behind it.</li>
     *   <li>If no such path exists (the hero is in a part of the maze this enemy can never reach,
     *       for example behind a well or a loophole, or the corridor is completely blocked), the
     *       enemy wanders like the Easy level instead of standing still for the rest of the game.</li>
     * </ol>
     *
     * <p>Randomness is drawn only in the two wandering cases, and only through {@code ctx.random()},
     * so a seeded game still replays identically.
     *
     * @param from the enemy's current position
     * @param ctx  the maze, hero position, cells of the other enemies and the game's random source
     * @return a legal neighbour of {@code from}, or {@code from} when the enemy cannot move at all
     */
    @Override
    public Position nextPosition(Position from, MovementContext ctx) {
        Position hero = ctx.heroPosition();
        if (from.equals(hero)) {
            return from;
        }
        if (!ctx.heroIsHuntable()) {
            return wander.nextPosition(from, ctx);
        }
        List<Position> path = pathFinder.shortestPath(ctx.maze(), from, hero,
                p -> ctx.isEnemyGround(p) && !ctx.occupied().contains(p));
        if (path.size() >= 2 && ctx.legalNeighbours(from).contains(path.get(1))) {
            return path.get(1);
        }
        return wander.nextPosition(from, ctx);
    }
}
