package com.alexu.cse223.labyrinth.domain.model;

/**
 * A maze broke a rule of MazeValidator. Mapped to HTTP 400 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class InvalidMazeException extends RuntimeException {

	/**
	 * Creates a new {@code InvalidMazeException}.
	 *
	 * @param message which rule was broken, for example "exactly one ENTRANCE required"
	 */
    public InvalidMazeException(String message) {
        super(message);
    }
}
