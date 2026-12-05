package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Score;

/**
 * Domain event. Fields: status: GameStatus, score: Score.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GameEnded extends GameEvent {
    // TODO fields + constructor: status: GameStatus, score: Score

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public GameEnded(String gameId, int turn, GameStatus status, Score score) {
        super(gameId, turn);
        throw new UnsupportedOperationException("TODO");
    }

    public GameStatus status() {
        throw new UnsupportedOperationException("TODO");
    }

    public Score score() {
        throw new UnsupportedOperationException("TODO");
    }

}
