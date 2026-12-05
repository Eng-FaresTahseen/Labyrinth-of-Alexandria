package com.alexu.cse223.labyrinth.domain.engine;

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
}
