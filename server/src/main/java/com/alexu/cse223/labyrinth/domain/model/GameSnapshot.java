package com.alexu.cse223.labyrinth.domain.model;

import java.util.List;

/**
 * Immutable read-only view of a game, mapped to GameStateDto by the api layer. score is null while IN_PROGRESS.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public record GameSnapshot(String gameId, String playerName, String levelId, GameStatus status, int turn,
                           int width, int height, List<String> grid, Position hero, int lives,
                           List<Position> enemies, List<Position> gems, int gemsCollected, Score score) {
}
