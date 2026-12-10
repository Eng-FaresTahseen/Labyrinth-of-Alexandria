package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;

/**
 * Immutable read-only view of a game, mapped to GameStateDto by the api layer. score is null while IN_PROGRESS.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 *
 * @param gameId the game id
 * @param playerName the player's name
 * @param levelId the level id
 * @param status IN_PROGRESS, WON or LOST
 * @param turn turns played so far
 * @param width number of columns
 * @param height number of rows
 * @param grid one string per row using # . S E O L
 * @param hero the hero's cell
 * @param lives the hero's lives
 * @param enemies the cells of all enemies
 * @param gems the cells of the gems on the board
 * @param gemsCollected gems picked up so far
 * @param score the final score, or null while IN_PROGRESS
 */
public record GameSnapshot(String gameId, String playerName, String levelId, GameStatus status, int turn,
                           int width, int height, List<String> grid, Position hero, int lives,
                           List<Position> enemies, List<Position> gems, int gemsCollected, Score score) {
}
