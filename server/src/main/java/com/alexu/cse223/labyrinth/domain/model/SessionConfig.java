package com.alexu.cse223.labyrinth.domain.model;

/**
 * Configuration of one game; the seed is always resolved (never null) so restart replays.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public record SessionConfig(String mazeId, String levelId, long seed, double gemProbability, int maxGems) {
}
