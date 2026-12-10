package com.alexu.cse223.labyrinth.facade;

/**
 * Input of GameFacade.startGame; seed may be null.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 10</p>
 *
 * @param playerName the player's display name
 * @param mazeId id of the maze template to play
 * @param levelId id of the difficulty level (selects the enemy strategy)
 * @param seed optional seed for a replayable game; null lets the builder pick one from the clock
 */
public record StartGameCommand(String playerName, String mazeId, String levelId, Long seed) {
}
