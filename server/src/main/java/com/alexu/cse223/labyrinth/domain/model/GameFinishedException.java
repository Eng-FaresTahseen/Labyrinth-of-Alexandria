package com.alexu.cse223.labyrinth.domain.model;

/**
 * Move on a game that is already WON or LOST. Mapped to HTTP 409 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class GameFinishedException extends RuntimeException {

	/**
	 * Creates a new {@code GameFinishedException}.
	 *
	 * @param gameId the finished game; it appears in the message
	 */
    public GameFinishedException(String gameId) {
        super("Game already finished: " + gameId);
    }
}
