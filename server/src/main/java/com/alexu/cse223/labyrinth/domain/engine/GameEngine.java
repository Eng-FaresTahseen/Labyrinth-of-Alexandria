package com.alexu.cse223.labyrinth.domain.engine;

import java.time.Clock;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.Direction;

/**
 * Stateless turn loop. Fields: EventBus, CellEffectResolver, GemSpawner, Clock.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 10, 12</p>
 */
public class GameEngine {
    // TODO public API (see the diagram):
    //   GameSnapshot begin(GameSession)  -> publishes GameStarted
    //   TurnResult playTurn(GameSession, Direction)  (diagram 12)
    //   void discard(String gameId)  -> publishes GameDeleted

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GameEngine(EventBus eventBus, CellEffectResolver cellEffects, GemSpawner gemSpawner, Clock clock) {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSnapshot begin(GameSession session) {
        throw new UnsupportedOperationException("TODO");
    }

    public TurnResult playTurn(GameSession session, Direction direction) {
        throw new UnsupportedOperationException("TODO");
    }

    public void discard(String gameId) {
        throw new UnsupportedOperationException("TODO");
    }

}
