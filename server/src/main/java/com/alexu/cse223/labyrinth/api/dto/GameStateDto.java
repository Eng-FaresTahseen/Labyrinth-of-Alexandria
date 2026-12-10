package com.alexu.cse223.labyrinth.api.dto;

import java.util.List;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param gameId the game id
 * @param status status of the game, or the HTTP status code for an error
 * @param playerName the player's name
 * @param levelId the level id
 * @param turn turns played so far
 * @param width number of columns
 * @param height number of rows
 * @param grid one string per row using # . S E O L
 * @param hero the hero's cell
 * @param lives the hero's lives
 * @param enemies the cells of all enemies
 * @param gems the cells of the gems on the board
 * @param gemsCollected gems picked up so far
 * @param score the final score, or null while in progress
 */
public record GameStateDto(String gameId, String status, String playerName, String levelId, int turn, int width, int height,
                           List<String> grid, PositionDto hero, int lives, List<PositionDto> enemies,
                           List<PositionDto> gems, int gemsCollected, ScoreDto score) {
}
