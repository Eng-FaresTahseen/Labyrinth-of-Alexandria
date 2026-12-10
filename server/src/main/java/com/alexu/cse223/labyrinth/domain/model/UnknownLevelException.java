package com.alexu.cse223.labyrinth.domain.model;

/**
 * No level with this id. Mapped to HTTP 400 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class UnknownLevelException extends RuntimeException {

	/**
	 * Creates a new {@code UnknownLevelException}.
	 *
	 * @param levelId the unknown level id; it appears in the message
	 */
    public UnknownLevelException(String levelId) {
        super("Unknown level: " + levelId);
    }
}
