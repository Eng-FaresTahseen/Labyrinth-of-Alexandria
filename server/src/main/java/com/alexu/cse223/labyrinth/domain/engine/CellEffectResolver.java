package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.LossCause;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Applies the effect of the hero's target cell: enemy first, then EXIT / WELL / LOOPHOLE / gem (D1, D4).
 *
 * <p>The resolver changes the session (hero, gems, game status) and <em>returns</em> the events
 * that describe what happened. It never publishes them: {@code GameEngine} owns the event bus
 * and publishes the returned events in list order.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 12</p>
 */
public class CellEffectResolver {

    private final Clock clock;

    /**
     * Creates a resolver.
     *
     * @param clock the time source used to stamp the end of a won game ({@code clock.instant()});
     *              read only through this clock, never from the system time directly; must not be null
     * @throws NullPointerException if {@code clock} is null
     */
    public CellEffectResolver(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Applies what happens when the hero has just walked onto {@code target}.
     *
     * <p>Precedence (first match wins):
     * <ol>
     *   <li>An enemy stands on the cell (D1): the hero loses a life and respawns on the entrance.
     *       A gem lying on the same cell stays uncollected.</li>
     *   <li>EXIT: the game is finished as WON with {@code clock.instant()}.</li>
     *   <li>WELL: the hero loses a life and respawns on the entrance.</li>
     *   <li>LOOPHOLE: the hero is moved to the partner loophole. No life is lost.</li>
     *   <li>FLOOR with a gem: the hero gains a life (never above the cap) and the gem is collected.</li>
     *   <li>Any other cell (plain FLOOR, ENTRANCE): nothing happens.</li>
     * </ol>
     *
     * <p>This method must be called once per walked-onto cell. It is deliberately <em>not</em>
     * called again for the partner loophole, so a teleport never re-triggers (D4).
     * It does not check whether the hero lost her last life: the engine does that afterwards.
     *
     * @param session the active game; its hero, gems and status may be changed; must not be null
     * @param target  the already-validated destination cell; GameEngine must ensure that it is inside the maze before calling this method
     * @return the events to publish, in order; empty if the cell has no effect (never null)
     * @throws  NullPointerException if {@code session} or {@code target} is null
     * @throws IllegalArgumentException if {@code target} is a LOOPHOLE without a registered partner
     */
    public List<GameEvent> apply(GameSession session, Position target) {
        
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(target, "target");
        
        Maze maze = session.maze();
        if (session.enemyAt(target).isPresent()) {
            return List.of(loseLife(session, LossCause.ENEMY));
        }
        switch (maze.cellAt(target)) {
            case EXIT:
                return List.of(winGame(session));
            case WELL:
                return List.of(loseLife(session, LossCause.WELL));
            case LOOPHOLE:
                return List.of(teleport(session, target));
            case FLOOR:
                return collectGemIfPresent(session, target);
            default:
                return List.of();
        }
    }

    /** Takes one life, puts the hero back on the entrance and describes it in a LifeLost event. */
    private GameEvent loseLife(GameSession session, LossCause cause) {
        Hero hero = session.hero();
        Position entrance = session.maze().entrance();
        hero.loseLife();
        hero.respawnAt(entrance);
        return new LifeLost(session.id(), session.turn(), cause, hero.lives(), entrance);
    }

    /** Finishes the game as WON; the score exists only after finish(), so it is read afterwards. */
    private GameEvent winGame(GameSession session) {
        session.finish(GameStatus.WON, clock.instant());
        return new GameEnded(session.id(), session.turn(), GameStatus.WON, session.score().orElseThrow());
    }

    /** Moves the hero to the partner loophole; the partner's own effect is intentionally not applied. */
    private GameEvent teleport(GameSession session, Position loophole) {
        Position partner = session.maze().loopholePartner(loophole);
        session.hero().moveTo(partner);
        return new TeleportedThroughLoophole(session.id(), session.turn(), loophole, partner);
    }

    /** Gives +1 life (capped by Hero) and removes the gem, or does nothing if the cell has no gem. */
    private List<GameEvent> collectGemIfPresent(GameSession session, Position target) {
        Optional<Gem> gem = session.gemAt(target);
        if (gem.isEmpty()) {
            return List.of();
        }
        Hero hero = session.hero();
        hero.gainLife();
        session.collectGem(gem.get());
        return List.of(new GemCollected(session.id(), session.turn(), hero.lives(), session.gemsCollected()));
    }
}
