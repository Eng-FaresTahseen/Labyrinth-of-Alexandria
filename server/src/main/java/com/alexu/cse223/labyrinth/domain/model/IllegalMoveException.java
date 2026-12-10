package com.alexu.cse223.labyrinth.domain.model;

/**
 * Move into a WALL or off the grid; the turn is not consumed. Mapped to HTTP 400 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class IllegalMoveException extends RuntimeException {

	/**
	 * Creates a new {@code IllegalMoveException}.
	 *
	 * @param message why the move was rejected
	 */
    public IllegalMoveException(String message) {
        super(message);
    }
}
