package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Domain event. Fields: at.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GemSpawned extends GameEvent {
    // TODO fields + constructor: at

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GemSpawned(String gameId, int turn, Position at) {
        super(gameId, turn);
        throw new UnsupportedOperationException("TODO");
    }

    public Position at() {
        throw new UnsupportedOperationException("TODO");
    }

}
