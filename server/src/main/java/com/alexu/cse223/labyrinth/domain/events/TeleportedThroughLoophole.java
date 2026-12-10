package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.Objects;

/**
 * Published when the hero is moved from the LOOPHOLE she walked onto to its partner. No life is lost.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class TeleportedThroughLoophole extends GameEvent {

    private final Position from;
    private final Position to;

    /**
     * Creates a new {@code TeleportedThroughLoophole}.
     *
     * @param gameId the game
     * @param turn   the turn counter
     * @param from   the loophole the hero walked onto; must not be null
     * @param to     the partner loophole she arrived on; must not be null
     * @throws NullPointerException if {@code from} or {@code to} is null
     */
    public TeleportedThroughLoophole(String gameId, int turn, Position from, Position to) {
        super(gameId, turn);
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
    }

    /**
     * Returns the loophole the hero entered.
     *
     * @return the loophole the hero entered
     */
    public Position from() {
        return from;
    }

    /**
     * Returns the partner loophole the hero arrived on.
     *
     * @return the partner loophole the hero arrived on
     */
    public Position to() {
        return to;
    }
}
