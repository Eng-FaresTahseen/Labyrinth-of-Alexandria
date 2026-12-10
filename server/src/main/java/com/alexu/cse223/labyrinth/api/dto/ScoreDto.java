package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param gemsCollected gems picked up so far
 * @param turnsTaken turns played
 * @param livesRemaining lives left at the end
 * @param elapsedSeconds whole seconds between the start and the end of the game
 */
public record ScoreDto(int gemsCollected, int turnsTaken, int livesRemaining, long elapsedSeconds) {
}
