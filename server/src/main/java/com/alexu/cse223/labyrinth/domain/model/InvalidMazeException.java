package com.alexu.cse223.labyrinth.domain.model;

/**
 * A maze broke a rule of MazeValidator. Mapped to HTTP 400 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class InvalidMazeException extends RuntimeException {

    public InvalidMazeException(String message) {
        super(message);
    }
}
