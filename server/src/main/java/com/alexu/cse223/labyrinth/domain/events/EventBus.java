package com.alexu.cse223.labyrinth.domain.events;

/**
 * Subject: keeps listeners in a CopyOnWriteArrayList and delivers every published event.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class EventBus {
    // TODO public API (see the diagram):
    //   register(GameEventListener)
    //   unregister(GameEventListener)
    //   publish(GameEvent)

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public void register(GameEventListener listener) {
        throw new UnsupportedOperationException("TODO");
    }

    public void unregister(GameEventListener listener) {
        throw new UnsupportedOperationException("TODO");
    }

    public void publish(GameEvent event) {
        throw new UnsupportedOperationException("TODO");
    }

}
