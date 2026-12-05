package com.alexu.cse223.labyrinth.domain.model;

/**
 * Describes one difficulty level.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 06</p>
 */
public record LevelDescriptor(String id, String displayName, int enemyCount) {
}
