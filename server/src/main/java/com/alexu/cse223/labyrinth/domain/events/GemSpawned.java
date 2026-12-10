package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.Objects;

/**
 * Published when a new gem appears on a free FLOOR cell at the end of a turn.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GemSpawned extends GameEvent {

    private final Position at;

    /**
     * Creates a new {@code GemSpawned}.
     *
     * @param gameId the game
     * @param turn   the turn counter
     * @param at     the cell the gem appeared on; must not be null
     * @throws NullPointerException if {@code at} is null
     */
    public GemSpawned(String gameId, int turn, Position at) {
        super(gameId, turn);
        this.at = Objects.requireNonNull(at, "at");
    }

    /**
     * Returns the cell the gem appeared on.
     *
     * @return the cell the gem appeared on
     */
    public Position at() {
        return at;
    }
}
