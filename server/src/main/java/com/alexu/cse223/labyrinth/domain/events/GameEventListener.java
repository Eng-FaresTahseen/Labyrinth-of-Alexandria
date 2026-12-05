package com.alexu.cse223.labyrinth.domain.events;

/**
 * Observer of domain events.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public interface GameEventListener {

    /** Called by EventBus for every published event. */
    void onEvent(GameEvent event);
}
