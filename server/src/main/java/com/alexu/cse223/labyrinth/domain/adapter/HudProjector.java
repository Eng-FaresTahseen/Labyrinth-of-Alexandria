package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.events.GameDeleted;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GameEventListener;
import com.alexu.cse223.labyrinth.domain.events.GameStarted;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.model.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Observer + adapter: builds the HUD of every game from the events alone (it never reads a
 * {@code GameSession}). Registered on the {@code EventBus} by {@code AppConfig}.
 *
 * <p>Compass (D14): straight-line bearing from the hero to the nearest exit (Euclidean
 * distance, ties go to the first exit in maze order); 0 degrees = up, clockwise.</p>
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 08</p>
 */
public class HudProjector implements GameEventListener {

    /** Creates the HudProjector with its default settings; it keeps no state outside its own fields. */
    public HudProjector() {
    }

    private static final String[] COMPASS_8 = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    private final Map<String, HudState> states = new ConcurrentHashMap<>();

    /**
     * Updates the HUD state of the event's game.
     * {@code GameStarted} creates (or, on restart, overwrites) the state; {@code GameDeleted}
     * removes it; events of an unknown game are ignored.
     *
     * @param event any published game event
     */
    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof GameStarted started) {
            states.put(started.gameId(),
                    new HudState(started.lives(), started.hero(), started.exits(), started.levelId()));
            return;
        }
        if (event instanceof GameDeleted) {
            states.remove(event.gameId());
            return;
        }
        states.computeIfPresent(event.gameId(), (id, state) -> {
            synchronized (state) {
                apply(state, event);
            }
            return state;
        });
    }

    private static void apply(HudState state, GameEvent event) {
        // Every event carries the turn it belongs to, so the HUD turn is right even when
        // the game ends on this turn (then no TurnCompleted is published).
        state.turn = Math.max(state.turn, event.turn());
        if (event instanceof HeroMoved moved) {
            state.position = moved.to();
        } else if (event instanceof TeleportedThroughLoophole teleported) {
            state.position = teleported.to();
        } else if (event instanceof LifeLost lost) {
            state.lives = lost.livesLeft();
            state.position = lost.respawnAt();
        } else if (event instanceof GemCollected collected) {
            state.lives = collected.lives();
            state.gemsCollected = collected.gemsCollected();
        }
        // TurnCompleted, GemSpawned, GameEnded: only the turn above.
    }

    /**
     * Returns the current HUD of a game.
     *
     * @param gameId id of the game
     * @return an immutable snapshot, including the compass towards the nearest exit
     * @throws GameNotFoundException if no {@code GameStarted} was seen for this id, or the game was deleted
     */
    public HudSnapshot snapshot(String gameId) {
        HudState state = states.get(gameId);
        if (state == null) {
            throw new GameNotFoundException("No game with id " + gameId);
        }
        synchronized (state) {
            Position exit = nearestExit(state.position, state.exits);
            double bearing = exit == null ? 0.0 : bearing(state.position, exit);
            return new HudSnapshot(state.lives, state.position, state.turn, bearing, compass8(bearing),
                    state.gemsCollected, state.levelId);
        }
    }

    /**
     * Nearest exit by Euclidean distance; ties go to the first exit in the list.
     *
     * @param hero  hero position
     * @param exits exits in maze order
     * @return the nearest exit, or {@code null} if the list is empty
     */
    static Position nearestExit(Position hero, List<Position> exits) {
        Position best = null;
        long bestDistance = Long.MAX_VALUE;
        for (Position exit : exits) {
            long dx = exit.x() - hero.x();
            long dy = exit.y() - hero.y();
            long distance = dx * dx + dy * dy; // squared distance: same order, no rounding
            if (distance < bestDistance) {      // strict '<' keeps the first exit on a tie
                best = exit;
                bestDistance = distance;
            }
        }
        return best;
    }

    /**
     * Bearing from {@code from} to {@code to}, with 0 = up (N) and angles growing clockwise.
     * y grows downwards, so "up" is {@code -dy}.
     *
     * @param from start position
     * @param to   target position
     * @return degrees in [0, 360)
     */
    static double bearing(Position from, Position to) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();
        return (Math.toDegrees(Math.atan2(dx, -dy)) + 360) % 360;
    }

    /**
     * @param bearingDegrees a bearing in [0, 360)
     * @return one of N, NE, E, SE, S, SW, W, NW
     */
    static String compass8(double bearingDegrees) {
        return COMPASS_8[(int) Math.round(bearingDegrees / 45) % 8];
    }
}
