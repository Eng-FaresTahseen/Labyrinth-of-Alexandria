package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param id the id used in requests
 * @param name the display name
 * @param width number of columns
 * @param height number of rows
 */
public record MazeSummaryDto(String id, String name, int width, int height) {
}
