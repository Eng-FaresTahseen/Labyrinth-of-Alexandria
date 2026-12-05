package com.alexu.cse223.labyrinth.domain.engine;

import java.time.Clock;
import java.util.List;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Applies the effect of the hero's target cell: enemy first, then EXIT / WELL / LOOPHOLE / gem (D1, D4).
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 12</p>
 */
public class CellEffectResolver {
    // TODO public API (see the diagram):
    //   List<GameEvent> apply(GameSession, Position target)

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public CellEffectResolver(Clock clock) {
        throw new UnsupportedOperationException("TODO");
    }

    public List<GameEvent> apply(GameSession session, Position target) {
        throw new UnsupportedOperationException("TODO");
    }

}
