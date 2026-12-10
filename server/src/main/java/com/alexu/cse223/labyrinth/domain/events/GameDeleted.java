package com.alexu.cse223.labyrinth.domain.events;

/**
 * Published when a game is deleted, so every observer can drop the state it keeps for that game.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GameDeleted extends GameEvent {

    /**
     * Creates a new {@code GameDeleted}.
     *
     * @param gameId the deleted game
     * @param turn   the turn counter at the moment of deletion
     */
    public GameDeleted(String gameId, int turn) {
        super(gameId, turn);
    }
}
