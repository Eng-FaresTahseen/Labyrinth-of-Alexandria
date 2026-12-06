package com.alexu.cse223.labyrinth.domain.model;

/**
 * Configuration of one game; the seed is always resolved (never null) so restart replays.
 * 
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 * 
 * @param mazeId         id of the maze template the game was built from
 * @param levelId        id of the enemy movement strategy (for example "easy")
 * @param seed           the seed actually used by the game's RandomSource; never "absent"
 * @param gemProbability chance p, between 0.0 and 1.0, that a gem spawns on a turn
 * @param maxGems        largest number of gems allowed on the board at once (G)
 */

public record SessionConfig(String mazeId, String levelId, long seed, double gemProbability, int maxGems) {
}