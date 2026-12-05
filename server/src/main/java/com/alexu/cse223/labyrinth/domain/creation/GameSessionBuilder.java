package com.alexu.cse223.labyrinth.domain.creation;

import java.time.Clock;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;
import com.alexu.cse223.labyrinth.domain.model.GameSession;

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

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GameSessionBuilder(MazeCatalogue catalogue, InhabitantFactory inhabitants, StrategyRegistry strategies, Clock clock) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSessionBuilder playerName(String playerName) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSessionBuilder forMaze(String mazeId) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSessionBuilder level(String levelId) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSessionBuilder seed(long seed) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSessionBuilder gemRate(double probability, int maxGems) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSession build() {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSession restartOf(GameSession previous) {
        throw new UnsupportedOperationException("TODO");
    }

}
