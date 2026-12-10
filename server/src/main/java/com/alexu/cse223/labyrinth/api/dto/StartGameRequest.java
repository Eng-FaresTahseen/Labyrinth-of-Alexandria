package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param playerName the player's name
 * @param mazeId id of the maze to play
 * @param levelId the level id
 * @param seed optional seed for a replayable game
 */
public record StartGameRequest(String playerName, String mazeId, String levelId, Long seed) {
}
