package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Domain event. Fields: from, to.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class TeleportedThroughLoophole extends GameEvent {
    // TODO fields + constructor: from, to

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public TeleportedThroughLoophole(String gameId, int turn, Position from, Position to) {
        super(gameId, turn);
        throw new UnsupportedOperationException("TODO");
    }

    public Position from() {
        throw new UnsupportedOperationException("TODO");
    }

    public Position to() {
        throw new UnsupportedOperationException("TODO");
    }

}
