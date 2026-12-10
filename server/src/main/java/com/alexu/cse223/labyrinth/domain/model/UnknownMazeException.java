package com.alexu.cse223.labyrinth.domain.model;

/**
 * No maze with this id. Mapped to HTTP 404 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class UnknownMazeException extends RuntimeException {

	/**
	 * Creates a new {@code UnknownMazeException}.
	 *
	 * @param mazeId the unknown maze id; it appears in the message
	 */
    public UnknownMazeException(String mazeId) {
        super("Unknown maze: " + mazeId);
    }
}
