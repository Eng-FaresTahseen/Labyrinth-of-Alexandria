package com.alexu.cse223.labyrinth.facade;

/**
 * Input of GameFacade.startGame; seed may be null.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 10</p>
 */
public record StartGameCommand(String playerName, String mazeId, String levelId, Long seed) {
}
