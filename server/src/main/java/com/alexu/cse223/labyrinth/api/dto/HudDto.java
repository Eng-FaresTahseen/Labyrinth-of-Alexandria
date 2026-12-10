package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param lives the hero's lives
 * @param x the column, from 0 on the left
 * @param y the row, from 0 at the top
 * @param turn turns played so far
 * @param bearingDegrees clockwise bearing to the nearest exit, 0 is straight up
 * @param compass8 the bearing as N, NE, E, SE, S, SW, W or NW
 * @param gemsCollected gems picked up so far
 * @param levelId the level id
 */
public record HudDto(int lives, int x, int y, int turn, double bearingDegrees, String compass8, int gemsCollected, String levelId) {
}
