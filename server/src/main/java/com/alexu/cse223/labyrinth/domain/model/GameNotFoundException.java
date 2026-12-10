package com.alexu.cse223.labyrinth.domain.model;

/**
 * No game with this id. Mapped to HTTP 404 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class GameNotFoundException extends RuntimeException {

	/**
	 * Creates a new {@code GameNotFoundException}.
	 *
	 * @param gameId the id that was not found; it appears in the message
	 */
    public GameNotFoundException(String gameId) {
        super("Game not found: " + gameId);
    }
}
