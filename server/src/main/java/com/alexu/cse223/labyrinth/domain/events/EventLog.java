package com.alexu.cse223.labyrinth.domain.events;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observer that remembers every event of every game, in publish order, and forgets a game when it
 * receives that game's {@link GameDeleted}. Thread-safe, because requests for different games
 * arrive on different threads.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class EventLog implements GameEventListener {

    /** Creates the EventLog with its default settings; it keeps no state outside its own fields. */
    public EventLog() {
    }

    private final Map<String, List<GameEvent>> entries = new ConcurrentHashMap<>();

    /**
     * Records the event under its game id. A {@link GameDeleted} is not recorded: it removes the
     * whole history of that game instead.
     *
     * @param event the event to record; must not be null
     * @throws NullPointerException if {@code event} is null
     */
    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof GameDeleted) {
            entries.remove(event.gameId());
            return;
        }
        entries.computeIfAbsent(event.gameId(), id -> new CopyOnWriteArrayList<>()).add(event);
    }

    /**
     * Returns the events recorded for a game.
     *
     * @param gameId the game id
     * @return an unmodifiable copy in publish order; empty for an unknown or deleted game
     */
    public List<GameEvent> entries(String gameId) {
        List<GameEvent> list = entries.get(gameId);
        return list == null ? List.of() : List.copyOf(list);
    }
}
