package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record MazeSummaryDto(String id, String name, int width, int height) {
}
