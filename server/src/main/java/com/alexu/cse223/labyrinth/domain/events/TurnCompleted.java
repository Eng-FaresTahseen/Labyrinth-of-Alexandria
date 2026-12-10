package com.alexu.cse223.labyrinth.domain.events;

/**
 * Published at the end of a full turn. A turn that ends the game publishes
 * {@link GameEnded} instead. The HUD reads the turn number from it.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class TurnCompleted extends GameEvent {

    /**
     * Creates a new {@code TurnCompleted}.
     *
     * @param gameId the game
     * @param turn   the turn that has just finished
     */
    public TurnCompleted(String gameId, int turn) {
        super(gameId, turn);
    }
}
