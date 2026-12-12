package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record HudDto(int lives, int x, int y, int turn, double bearingDegrees, String compass8, int gemsCollected, String levelId) {
}
