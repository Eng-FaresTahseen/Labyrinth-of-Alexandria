package com.alexu.cse223.labyrinth.domain.model;

/**
 * Lifecycle status of a game.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public enum GameStatus {
    /** The game accepts moves. */
    IN_PROGRESS,
    /** The hero reached an exit; no more moves are accepted. */
    WON,
    /** The hero ran out of lives; no more moves are accepted. */
    LOST
}
