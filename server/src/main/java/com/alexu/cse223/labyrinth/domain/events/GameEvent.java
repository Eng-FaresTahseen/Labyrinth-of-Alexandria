package com.alexu.cse223.labyrinth.domain.events;

import java.util.Objects;

/**
 * Base class of every domain event: the game it belongs to and the turn it happened on.
 *
 * <p>Events are immutable facts about something that already happened: final fields, accessors,
 * no setters. The engine publishes them on the {@link EventBus} and observers (the HUD projector,
 * the event log) react without the engine knowing who they are.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public abstract class GameEvent {

    private final String gameId;
    private final int turn;

    /**
     * Creates the common part of an event.
     *
     * @param gameId the id of the game the event belongs to; must not be null
     * @param turn   the game's turn counter when the event was published (0 before the first move)
     * @throws NullPointerException if {@code gameId} is null
     */
    protected GameEvent(String gameId, int turn) {
        this.gameId = Objects.requireNonNull(gameId, "gameId");
        this.turn = turn;
    }

    /**
     * Returns the id of the game this event belongs to; never null.
     *
     * @return the id of the game this event belongs to; never null
     */
    public String gameId() {
        return gameId;
    }

    /**
     * Returns the turn counter at the moment of the event; 0 for {@link GameStarted}.
     *
     * @return the turn counter at the moment of the event; 0 for {@link GameStarted}
     */
    public int turn() {
        return turn;
    }
}
