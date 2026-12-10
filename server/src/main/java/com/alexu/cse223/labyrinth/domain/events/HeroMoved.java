package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.Objects;

/**
 * Published when the hero walks onto a new cell after a legal move. A respawn does not publish it
 * (see {@link LifeLost}) and neither does a teleport (see {@link TeleportedThroughLoophole}).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class HeroMoved extends GameEvent {

    private final Position from;
    private final Position to;

    /**
     * @param gameId the game
     * @param turn   the turn counter after the move
     * @param from   the cell the hero left; must not be null
     * @param to     the cell the hero entered; must not be null
     * @throws NullPointerException if an argument is null
     */
    public HeroMoved(String gameId, int turn, Position from, Position to) {
        super(gameId, turn);
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
    }

    /** @return the cell the hero left */
    public Position from() {
        return from;
    }

    /** @return the cell the hero entered */
    public Position to() {
        return to;
    }
}
