package com.alexu.cse223.labyrinth.api.dto;

import java.time.Instant;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param timestamp when the error was produced, from the injected clock
 * @param status status of the game, or the HTTP status code for an error
 * @param error the HTTP reason phrase
 * @param message a readable explanation, never a stack trace
 * @param path the request URI that failed
 */
public record ErrorDto(Instant timestamp, int status, String error, String message, String path) {
}
