package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Hard level: the enemy hunts the hero through the maze. Every turn it recomputes an A* shortest
 * path over free FLOOR cells to the hero and takes the first step, but only while the hero is within its
 * detection range ({@value #DEFAULT_DETECTION_RANGE} cells by default); farther away it patrols. When the hero cannot be
 * reached (she is on a safe cell, or in a part of the maze the enemy cannot enter) it patrols
 * instead of freezing (D26). The strategy uses no randomness (D28).
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
@Component
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    /** Level id used in requests and in {@code SessionConfig}. */
    public static final String LEVEL_ID = "hard";

    private static final LevelDescriptor DESCRIPTOR = new LevelDescriptor(LEVEL_ID, "Hard", 4);

    /** Default detection range: how many cells away (Manhattan distance) an enemy notices the hero. */
    public static final int DEFAULT_DETECTION_RANGE = 8;

    private final AStarPathFinder pathFinder;
    private final int detectionRange;

    /**
     * Creates a new {@code ShortestPathChaseStrategy}.
     *
     * @param pathFinder the A* implementation to use; must not be null
     * @throws NullPointerException if {@code pathFinder} is null
     */
    @Autowired
    public ShortestPathChaseStrategy(AStarPathFinder pathFinder) {
        this(pathFinder, DEFAULT_DETECTION_RANGE);
    }

    /**
     * Creates a strategy whose enemies only hunt a hero within {@code detectionRange} cells.
     *
     * @param pathFinder     the A* implementation to use; must not be null
     * @param detectionRange Manhattan distance within which the hero is detected; use
     *                       {@link Integer#MAX_VALUE} for unlimited range
     * @throws NullPointerException     if {@code pathFinder} is null
     * @throws IllegalArgumentException if {@code detectionRange} is negative
     */
    public ShortestPathChaseStrategy(AStarPathFinder pathFinder, int detectionRange) {
        this.pathFinder = Objects.requireNonNull(pathFinder, "pathFinder");
        if (detectionRange < 0) {
            throw new IllegalArgumentException("detectionRange must not be negative");
        }
        this.detectionRange = detectionRange;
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
     * Takes the first step of a A* shortest path to the hero, recomputed on every call.
     *
     * <ol>
     *   <li>If the hero already stands on this enemy's cell the enemy stays put.</li>
     *   <li>If the hero is out of reach (she stands on the ENTRANCE or a LOOPHOLE, which no enemy
     *       may enter, see {@link MovementContext#heroIsHuntable()}), the enemy patrols
     *       (see {@link #patrol}). This is what stops four hunters from besieging the ENTRANCE and trapping
     *       the hero there after every respawn (D26).</li>
     *   <li>Otherwise it searches a path over free FLOOR cells, treating the other enemies as
     *       obstacles, so a hunter goes round a blocked friend instead of freezing behind it.</li>
     *   <li>If no such path exists (the hero is in a part of the maze this enemy can never reach,
     *       for example behind a well or a loophole, or the corridor is completely blocked), the
     *       enemy patrols instead of standing still for the rest of the game.</li>
     * </ol>
     *
     * <p>No random number is ever drawn: patrolling follows a fixed rule (D28), so the next cell
     * depends only on the maze, the hero and the other enemies.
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
        if (!ctx.heroIsHuntable() || from.manhattanTo(hero) > detectionRange) {
            return patrol(from, ctx); // hero unreachable or too far away to be noticed: no A* at all
        }
        List<Position> path = pathFinder.shortestPath(ctx.maze(), from, hero,
                p -> ctx.isEnemyGround(p) && !ctx.occupied().contains(p));
        if (path.size() >= 2 && ctx.legalNeighbours(from).contains(path.get(1))) {
            return path.get(1);
        }
        return patrol(from, ctx);
    }

    @Override
    public boolean isDeterministic() {
        return true;
    }

    /**
     * Moves an enemy that has nobody to chase (the hero stands on a safe cell, or cannot be reached).
     * The enemy keeps pacing: it takes one of its free neighbours, picked by a fixed rule that depends only
     * on its own cell. It never freezes while it can move, and it uses no randomness, so the whole Hard
     * game stays deterministic and can be checked for solvability before it starts.
     */
    private static Position patrol(Position from, MovementContext ctx) {
        List<Position> legal = ctx.legalNeighbours(from);
        if (legal.isEmpty()) {
            return from;
        }
        return legal.get(Math.floorMod(from.x() * 31 + from.y() * 17, legal.size()));
    }
}
