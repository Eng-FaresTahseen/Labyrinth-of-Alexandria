package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
public record GameStateDto(String gameId, String status, String playerName, String levelId, int turn, int width, int height,
                           List<String> grid, PositionDto hero, int lives, List<PositionDto> enemies,
                           List<PositionDto> gems, int gemsCollected, ScoreDto score) {
}
