package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record ScoreDto(int gemsCollected, int turnsTaken, int livesRemaining, long elapsedSeconds) {
}
