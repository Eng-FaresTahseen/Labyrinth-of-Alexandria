package com.alexu.cse223.labyrinth.api.dto;

/**
 * DTO of the REST contract (JSON).
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 *
 * @param id the id used in requests
 * @param displayName the label shown to the player
 * @param enemyCount enemies placed at the start of a game
 */
public record LevelDto(String id, String displayName, int enemyCount) {
}
