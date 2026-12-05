package com.alexu.cse223.labyrinth.domain.engine;

import java.util.Optional;
import com.alexu.cse223.labyrinth.domain.creation.InhabitantFactory;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Gem;

/**
 * With probability p and fewer than G gems, places a gem on a free FLOOR cell via InhabitantFactory (D6).
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 04, 10</p>
 */
public class GemSpawner {
    // TODO public API (see the diagram):
    //   Optional<Gem> maybeSpawn(GameSession)

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GemSpawner(InhabitantFactory inhabitants) {
        throw new UnsupportedOperationException("TODO");
    }

    public Optional<Gem> maybeSpawn(GameSession session) {
        throw new UnsupportedOperationException("TODO");
    }

}
