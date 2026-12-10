package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import java.util.List;

/**
 * Result of one turn: the new snapshot and the events of the turn.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 10</p>
 *
 * @param snapshot the state of the game after the turn
 * @param events every event the turn published, in publish order
 */
public record TurnResult(GameSnapshot snapshot, List<GameEvent> events) {
}
