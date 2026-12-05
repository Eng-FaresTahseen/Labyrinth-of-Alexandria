package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;

/**
 * Domain event. Fields: lives, hero, exits, levelId.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GameStarted extends GameEvent {
    // TODO fields + constructor: lives, hero, exits, levelId

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GameStarted(String gameId, int turn, int lives, Position hero, List<Position> exits, String levelId) {
        super(gameId, turn);
        throw new UnsupportedOperationException("TODO");
    }

    public int lives() {
        throw new UnsupportedOperationException("TODO");
    }

    public Position hero() {
        throw new UnsupportedOperationException("TODO");
    }

    public List<Position> exits() {
        throw new UnsupportedOperationException("TODO");
    }

    public String levelId() {
        throw new UnsupportedOperationException("TODO");
    }

}
