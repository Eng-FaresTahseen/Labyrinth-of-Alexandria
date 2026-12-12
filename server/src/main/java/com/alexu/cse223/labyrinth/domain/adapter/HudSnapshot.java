package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Immutable HUD view returned by GET /api/games/{id}/hud.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 08</p>
 */
public record HudSnapshot(int lives, Position position, int turn, double bearingDegrees, String compass8,
                          int gemsCollected, String levelId) {
}
