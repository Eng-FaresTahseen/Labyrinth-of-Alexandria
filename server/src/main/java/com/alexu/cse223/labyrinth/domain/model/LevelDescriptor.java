package com.alexu.cse223.labyrinth.domain.model;

/**
 * Describes one difficulty level.
 * 
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 06</p>
 * 
 * 
 * @param id          unique key used in requests and in {@link SessionConfig#levelId()}
 *                    (for example "easy", "medium", "hard")
 * @param displayName human-readable label shown by the client (for example "Easy")
 * @param enemyCount  number of enemies placed at the start of a game; the spec requires at least 2
 */
public record LevelDescriptor(String id, String displayName, int enemyCount) {
}
