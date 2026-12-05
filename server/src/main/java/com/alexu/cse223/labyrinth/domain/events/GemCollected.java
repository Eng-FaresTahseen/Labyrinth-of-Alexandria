package com.alexu.cse223.labyrinth.domain.events;

/**
 * Domain event. Fields: lives, gemsCollected.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GemCollected extends GameEvent {
    // TODO fields + constructor: lives, gemsCollected

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GemCollected(String gameId, int turn, int lives, int gemsCollected) {
        super(gameId, turn);
        throw new UnsupportedOperationException("TODO");
    }

    public int lives() {
        throw new UnsupportedOperationException("TODO");
    }

    public int gemsCollected() {
        throw new UnsupportedOperationException("TODO");
    }

}
