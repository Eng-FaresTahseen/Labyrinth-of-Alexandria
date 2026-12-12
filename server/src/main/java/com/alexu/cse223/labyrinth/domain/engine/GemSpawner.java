package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.creation.InhabitantFactory;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SessionConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * With probability p and fewer than G gems, places a gem on a free FLOOR cell via InhabitantFactory (D6).
 *
 * <p>The spawner is stateless: p, G and the random source all come from the {@link GameSession}
 * it is given, so one instance serves every game. It only <em>decides</em> where a gem appears;
 * it does not add the gem to the session. {@code GameEngine} does that and publishes
 * {@code GemSpawned}.
 *
 * <p>Determinism: every call draws from the session's {@link RandomSource} in a fixed pattern
 * (one {@code nextDouble()}, then one {@code nextInt()} only if a gem will really be placed),
 * so the same seed always replays the same game.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 04, 10</p>
 */
public class GemSpawner {

    private final InhabitantFactory inhabitants;

    /**
     * Creates a spawner that builds gems through the given factory.
     *
     * @param inhabitants the only place allowed to create {@link Gem} objects; must not be null
     * @throws NullPointerException if {@code inhabitants} is null
     */
    public GemSpawner(InhabitantFactory inhabitants) {
        this.inhabitants = Objects.requireNonNull(inhabitants, "inhabitants");
    }

    /**
     * Makes one spawn attempt for the end of a turn.
     *
     * <p>Steps, in this exact order: (1) draw one {@code nextDouble()}; (2) give up if it is not
     * below {@code gemProbability}; (3) give up if the board already holds {@code maxGems} gems;
     * (4) list the free FLOOR cells in row-major order; (5) give up if there are none; (6) only
     * now draw {@code nextInt(freeCells.size())} to choose a cell and create the gem there.
     *
     * <p>A free cell is a FLOOR cell with no hero, no enemy and no gem on it. ENTRANCE, EXIT,
     * WELL, LOOPHOLE and WALL cells are never candidates.
     *
     * <p>Boundaries: with {@code gemProbability == 0.0} no gem ever spawns; with 1.0 a gem spawns
     * whenever the other conditions allow it (the draw is in [0, 1), so it is always below 1.0).
     *
     * @param session the game to spawn in; read only, never modified; must not be null
     * @return the newly created gem (not yet on the board), or empty if nothing spawns
     * @throws NullPointerException if {@code session} is null
     */
    public Optional<Gem> maybeSpawn(GameSession session) {
        RandomSource random = session.random();
        SessionConfig config = session.config();

        double roll = random.nextDouble();
        if (roll >= config.gemProbability()) {
            return Optional.empty();
        }
        if (session.gems().size() >= config.maxGems()) {
            return Optional.empty();
        }
        List<Position> freeCells = freeCells(session);
        if (freeCells.isEmpty()) {
            return Optional.empty();
        }
        Position chosen = freeCells.get(random.nextInt(freeCells.size()));
        return Optional.of(inhabitants.createGem(chosen));
    }

    /**
     * Lists the cells a gem may appear on, in row-major order (row by row, then column by column).
     * The order matters: the random index chosen later must mean the same cell on every replay.
     */
    private List<Position> freeCells(GameSession session) {
        Position heroCell = session.hero().position();
        List<Position> result = new ArrayList<>();
        for (Position cell : session.maze().freeFloorCells()) {
            boolean heroHere = cell.equals(heroCell);
            boolean enemyHere = session.enemyAt(cell).isPresent();
            boolean gemHere = session.gemAt(cell).isPresent();
            if (!heroHere && !enemyHere && !gemHere) {
                result.add(cell);
            }
        }
        return result;
    }
}
