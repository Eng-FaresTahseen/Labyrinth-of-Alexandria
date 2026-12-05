package com.alexu.cse223.labyrinth.domain.events;

/**
 * Observer that records every event per game (ConcurrentHashMap). Removes a game on GameDeleted.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class EventLog implements GameEventListener {

    @Override
    public void onEvent(GameEvent event) {
        throw new UnsupportedOperationException("TODO");
    }

    // TODO: public List<GameEvent> entries(String gameId)
}
