package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Score;

import java.util.Objects;

/**
 * Published once when the game ends in WON or LOST.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GameEnded extends GameEvent {

    private final GameStatus status;
    private final Score score;

    /**
     * Creates a new {@code GameEnded}.
     *
     * @param gameId the game
     * @param turn   the turn counter
     * @param status WON or LOST; must not be null
     * @param score  the final score; must not be null
     * @throws NullPointerException if {@code status} or {@code score} is null
     */
    public GameEnded(String gameId, int turn, GameStatus status, Score score) {
        super(gameId, turn);
        this.status = Objects.requireNonNull(status, "status");
        this.score = Objects.requireNonNull(score, "score");
    }

    /**
     * Returns WON or LOST.
     *
     * @return WON or LOST
     */
    public GameStatus status() {
        return status;
    }

    /**
     * Returns the final score.
     *
     * @return the final score
     */
    public Score score() {
        return score;
    }
}
