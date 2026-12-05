package com.alexu.cse223.labyrinth.domain.creation;

/**
 * Builder of GameSession. NOT a Spring bean: a new one per request (D19).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class GameSessionBuilder {
    // TODO public API (see the diagram):
    //   GameSessionBuilder(MazeCatalogue, InhabitantFactory, StrategyRegistry, Clock)
    //   playerName(..), forMaze(..), level(..), seed(..), gemRate(p, maxGems)
    //   GameSession build()
    //   GameSession restartOf(GameSession)  (same id, playerName, config)
}
