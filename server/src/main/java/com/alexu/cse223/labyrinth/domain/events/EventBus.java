package com.alexu.cse223.labyrinth.domain.events;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The subject of the Observer pattern. The engine publishes events here and does not know who
 * listens. Delivery is synchronous: {@link #publish(GameEvent)} returns only after every listener
 * has been called, in registration order.
 *
 * <p>Listeners live in a {@link CopyOnWriteArrayList}, so a listener may register or unregister
 * (even itself) while an event is being delivered, and concurrent requests never corrupt the list.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class EventBus {

    /** Creates the EventBus with its default settings; it keeps no state outside its own fields. */
    public EventBus() {
    }

    private final CopyOnWriteArrayList<GameEventListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Adds a listener. Registering the same listener twice has no effect, so it is never called
     * twice for one event.
     *
     * @param listener the listener to add; must not be null
     * @throws NullPointerException if {@code listener} is null
     */
    public void register(GameEventListener listener) {
        Objects.requireNonNull(listener, "listener");
        listeners.addIfAbsent(listener);
    }

    /**
     * Removes a listener. Has no effect if it was never registered. Events already being delivered
     * may still reach it.
     *
     * @param listener the listener to remove
     */
    public void unregister(GameEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * Delivers an event to every registered listener, one after another, before returning.
     * Does nothing when there are no listeners. An exception thrown by a listener propagates to the
     * caller and the listeners after it are skipped.
     *
     * @param event the event to deliver; must not be null
     * @throws NullPointerException if {@code event} is null
     */
    public void publish(GameEvent event) {
        Objects.requireNonNull(event, "event");
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
