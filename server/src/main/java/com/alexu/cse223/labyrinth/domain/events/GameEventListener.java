package com.alexu.cse223.labyrinth.domain.events;

/**
 * Observer of domain events. Implement it and register it on the {@link EventBus}; the engine
 * never has to change when a new observer is added.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public interface GameEventListener {

    /**
     * Called by the {@link EventBus} for every published event, synchronously and in publish order.
     * Implementations should be quick and must be safe to call from several threads, because
     * requests for different games run at the same time.
     *
     * @param event the event that was published; never null
     */
    void onEvent(GameEvent event);
}
