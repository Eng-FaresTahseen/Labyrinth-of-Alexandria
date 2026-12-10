package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param x the column, from 0 on the left
 * @param y the row, from 0 at the top
 */
public record PositionDto(int x, int y) {
}
