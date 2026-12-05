package com.alexu.cse223.labyrinth.domain.model;

/**
 * No game with this id. Mapped to HTTP 404 by ApiExceptionHandler.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 09</p>
 */
public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(String message) {
        super(message);
    }
}
