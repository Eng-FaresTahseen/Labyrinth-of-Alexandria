package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.GameDeleted;
import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GameStarted;
import com.alexu.cse223.labyrinth.domain.events.GemSpawned;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.LossCause;
import com.alexu.cse223.labyrinth.domain.events.TurnCompleted;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameFinishedException;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Stateless turn loop. Fields: EventBus, CellEffectResolver, GemSpawner, Clock.
 *
 * <p>One instance serves every game: all per-game data (hero, enemies, strategy, random source,
 * turn counter) lives in the {@link GameSession} that is passed to each call, and the engine
 * keeps only its four shared collaborators. The engine knows the {@link EventBus} but nothing
 * about the HUD: observers are attached elsewhere.
 *
 * <p>Every event of a turn is published to the bus and appended to the returned list in the same
 * order, through the private {@code emit} helper.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 10, 12</p>
 */
public class GameEngine {

    /**
     * Team-approved turn value for a {@code GameDeleted} event.
     *
     * <p>The deletion event uses turn 0 because {@link #discard(String)}
     * receives only the game ID, after the session has been removed.
     * Observers identify the deleted game using {@code gameId()} and do not
     * use this value as an ordinary gameplay turn.
     */
    static final int DELETED_EVENT_TURN = 0;

    private final EventBus eventBus;
    private final CellEffectResolver cellEffects;
    private final GemSpawner gemSpawner;
    private final Clock clock;

    /**
     * Creates the engine. All four collaborators are shared by every game.
     *
     * @param eventBus    where every event is published; must not be null
     * @param cellEffects applies the effect of the cell the hero walks onto; must not be null
     * @param gemSpawner  decides whether and where a new gem appears; must not be null
     * @param clock       time source for finishing a lost game; read only through this clock; must not be null
     * @throws NullPointerException if any argument is null
     */
    public GameEngine(EventBus eventBus, CellEffectResolver cellEffects, GemSpawner gemSpawner, Clock clock) {
        this.eventBus = Objects.requireNonNull(eventBus, "eventBus");
        this.cellEffects = Objects.requireNonNull(cellEffects, "cellEffects");
        this.gemSpawner = Objects.requireNonNull(gemSpawner, "gemSpawner");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Announces a new (or restarted) game to the observers and returns its first snapshot.
     *
     * <p>Publishes one {@code GameStarted} carrying the game id, the current turn (0 for a new
     * game), the hero's lives and position, every exit of the maze and the level id. The HUD
     * builds (or overwrites, on restart) its state from this event. Nothing in the session changes.
     *
     * @param session the game that is about to be played; must not be null
     * @return the immutable snapshot of the game as it is now
     * @throws NullPointerException if {@code session} is null
     */
    public GameSnapshot begin(GameSession session) {
        Hero hero = session.hero();
        eventBus.publish(new GameStarted(session.id(), session.turn(), hero.lives(), hero.position(),
                session.maze().exits(), session.config().levelId()));
        return session.snapshot();
    }

    /**
     * Plays exactly one complete turn (diagram 12).
     *
     * <ol>
     *   <li>Rejects a finished game, then rejects a target that is off the grid or a WALL, before
     *       anything is changed or published.</li>
     *   <li>Moves the hero, counts the turn and publishes {@code HeroMoved}.</li>
     *   <li>Asks the resolver for the destination's effect, once, and publishes its events in order.
     *       If that won the game, the turn ends here. If it cost a life, every enemy goes back to
     *       its spawn cell (D27).</li>
     *   <li>If the hero has no lives left, finishes the game as LOST and ends the turn.</li>
     *   <li>Moves every enemy in session list order using {@code session.strategy()}.</li>
     *   <li>If an enemy now stands on the hero, takes a life, respawns her and sends every enemy
     *       back to its spawn cell (D27); at zero lives the game is LOST and the turn ends.</li>
     *   <li>Attempts a gem spawn, then publishes {@code TurnCompleted}.</li>
     * </ol>
     *
     * <p>When the game ends (WON or LOST) no later step runs: no enemy moves, no gem spawns and
     * no {@code TurnCompleted} is published; the last event is {@code GameEnded}.
     *
     * @param session   the game to advance; must not be null
     * @param direction the hero's move; must not be null
     * @return the snapshot after the turn and every event of the turn, in publish order
     * @throws GameFinishedException if the game is already WON or LOST (maps to HTTP 409);
     *                               checked before the move is validated
     * @throws IllegalMoveException  if the target cell is outside the maze or a WALL (maps to HTTP 400);
     *                               the turn is not consumed and nothing is published
     * @throws NullPointerException  if {@code session} or {@code direction} is null
     */
    public TurnResult playTurn(GameSession session, Direction direction) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(direction, "direction");

        // Step 1: nothing may change before these two checks pass.
        if (session.isFinished()) {
            throw new GameFinishedException(session.id());
        }
        Hero hero = session.hero();
        Maze maze = session.maze();
        Position from = hero.position();
        Position target = from.step(direction);
        if (!maze.isInside(target)
        || maze.cellAt(target) == CellType.WALL) {
            throw new IllegalMoveException("Cannot move " + direction + " from " + from + " to " + target
                    + ": the cell is a wall or outside the maze");
        }

        List<GameEvent> events = new ArrayList<>();

        // Step 2: the hero moves.
        hero.moveTo(target);
        session.nextTurn();
        emit(events, new HeroMoved(session.id(), session.turn(), from, target));

        // Step 3: the destination takes effect (once; a teleport never calls the resolver again).
        boolean lostLifeOnCell = false;
        for (GameEvent event : cellEffects.apply(session, target)) {
            emit(events, event);
            lostLifeOnCell |= event instanceof LifeLost;
        }
        if (lostLifeOnCell) {
            session.returnEnemiesHome(); // D27: a fresh start after every lost life
        }
        if (session.isFinished()) {
            return resultOf(session, events); // the resolver won the game: enemies never move
        }

        // Step 4: the hero's own move can already have cost her last life.
        if (!hero.isAlive()) {
            finishAsLost(session, events);
            return resultOf(session, events);
        }

        // Step 5: every enemy takes one step.
        moveEnemies(session);

        // Step 6: an enemy may have walked onto the hero.
        if (session.enemyAt(hero.position()).isPresent()) {
            Position entrance = maze.entrance();
            hero.loseLife();
            hero.respawnAt(entrance);
            session.returnEnemiesHome(); // D27
            emit(events, new LifeLost(session.id(), session.turn(), LossCause.ENEMY, hero.lives(), entrance));
            if (!hero.isAlive()) {
                finishAsLost(session, events);
                return resultOf(session, events);
            }
        }

        // Step 7: the world may spawn a gem.
        Optional<Gem> spawned = gemSpawner.maybeSpawn(session);
        if (spawned.isPresent()) {
            Gem gem = spawned.get();
            session.addGem(gem);
            emit(events, new GemSpawned(session.id(), session.turn(), gem.position()));
        }

        // Step 8: the turn is complete.
        emit(events, new TurnCompleted(session.id(), session.turn()));
        return resultOf(session, events);
    }

    /**
     * Tells every observer that a game was deleted so they drop the state they keep for it.
     *
     * <p>Publishes one {@code GameDeleted}. The facade removes the session
     * before calling this method, so only the game ID is available.
     * The team-approved deletion-event convention uses turn 0.
     *
     * @param gameId the id of the deleted game; must not be null
     * @throws NullPointerException if {@code gameId} is null
     */
    public void discard(String gameId) {
        eventBus.publish(new GameDeleted(gameId, DELETED_EVENT_TURN));
    }

    /**
     * Moves each enemy one step, in the session's list order.
     *
     * <p>{@code occupied} holds the cells of the <em>other</em> enemies at the moment this enemy
     * decides (never the hero's cell, never its own), and is updated after every single move so
     * that two enemies cannot be sent to the same cell. The strategy receives a copy, so it cannot
     * change the engine's bookkeeping.
     */
    private void moveEnemies(GameSession session) {
        Set<Position> occupied = new LinkedHashSet<>(session.enemyPositions());
        Position heroCell = session.hero().position();
        for (Enemy enemy : session.enemies()) {
            Position current = enemy.position();
            occupied.remove(current);
            Set<Position> others = Collections.unmodifiableSet(new LinkedHashSet<>(occupied));
            MovementContext context = new MovementContext(session.maze(), heroCell, others, session.random());
            Position next = session.strategy().nextPosition(current, context);
            enemy.moveTo(next);
            occupied.add(next);
        }
    }

    /** Ends the game as LOST with the injected clock and publishes GameEnded. */
    private void finishAsLost(GameSession session, List<GameEvent> events) {
        session.finish(GameStatus.LOST, clock.instant());
        emit(events, new GameEnded(session.id(), session.turn(), GameStatus.LOST, session.score().orElseThrow()));
    }

    /** Publishes an event and records it in this turn's list, so the two can never disagree. */
    private void emit(List<GameEvent> events, GameEvent event) {
        eventBus.publish(event);
        events.add(event);
    }

    /** Builds the turn result with a defensive copy of the event list. */
    private TurnResult resultOf(GameSession session, List<GameEvent> events) {
        return new TurnResult(session.snapshot(), List.copyOf(events));
    }
}
