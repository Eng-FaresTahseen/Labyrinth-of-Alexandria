package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import java.util.List;

/**
 * Result of one turn: the new snapshot and the events of the turn.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 10</p>
 */
public record TurnResult(GameSnapshot snapshot, List<GameEvent> events) {
}
