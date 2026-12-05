package com.alexu.cse223.labyrinth.api.dto;

import java.time.Instant;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record ErrorDto(Instant timestamp, int status, String error, String message, String path) {
}
