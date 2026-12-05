package com.alexu.cse223.labyrinth.domain.events;

/**
 * Base class of every domain event: gameId and turn.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public abstract class GameEvent {
    // TODO public API (see the diagram):
    //   String gameId(), int turn()  (set in the constructor)

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    /** @param gameId game id  @param turn turn number when published */
    protected GameEvent(String gameId, int turn) {
        throw new UnsupportedOperationException("TODO");
    }

    public String gameId() {
        throw new UnsupportedOperationException("TODO");
    }

    public int turn() {
        throw new UnsupportedOperationException("TODO");
    }

}
