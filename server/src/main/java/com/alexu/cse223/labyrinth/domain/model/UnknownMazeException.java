package com.alexu.cse223.labyrinth.domain.model;

/**
 * No maze with this id. Mapped to HTTP 404 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class UnknownMazeException extends RuntimeException {

    public UnknownMazeException(String message) {
        super(message);
    }
}
