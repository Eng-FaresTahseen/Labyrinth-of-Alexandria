package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Domain event. Fields: cause: LossCause, livesLeft, respawnAt.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class LifeLost extends GameEvent {
    // TODO fields + constructor: cause: LossCause, livesLeft, respawnAt

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public LifeLost(String gameId, int turn, LossCause cause, int livesLeft, Position respawnAt) {
        super(gameId, turn);
        throw new UnsupportedOperationException("TODO");
    }

    public LossCause cause() {
        throw new UnsupportedOperationException("TODO");
    }

    public int livesLeft() {
        throw new UnsupportedOperationException("TODO");
    }

    public Position respawnAt() {
        throw new UnsupportedOperationException("TODO");
    }

}
