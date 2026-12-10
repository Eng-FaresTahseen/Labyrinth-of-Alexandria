package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Immutable HUD view returned by GET /api/games/{id}/hud.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 08</p>
 *
 * @param lives lives remaining
 * @param position the hero's cell
 * @param turn the current turn number
 * @param bearingDegrees clockwise bearing from the hero to the nearest exit; 0 is straight up
 * @param compass8 the bearing rounded to N, NE, E, SE, S, SW, W or NW
 * @param gemsCollected gems picked up so far
 * @param levelId the level id
 */
public record HudSnapshot(int lives, Position position, int turn, double bearingDegrees, String compass8,
                          int gemsCollected, String levelId) {
}
