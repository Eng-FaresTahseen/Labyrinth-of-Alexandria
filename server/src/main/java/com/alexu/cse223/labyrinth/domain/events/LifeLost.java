package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.Objects;

/**
 * Published when the hero loses a life. It carries {@code respawnAt} because a respawn publishes no
 * {@link HeroMoved}, and the HUD only learns the hero's new position from events (D3).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class LifeLost extends GameEvent {

    private final LossCause cause;
    private final int livesLeft;
    private final Position respawnAt;

    /**
     * Creates a new {@code LifeLost}.
     *
     * @param gameId    the game
     * @param turn      the turn counter
     * @param cause     ENEMY or WELL; must not be null
     * @param livesLeft the hero's lives after the loss, 0 or more
     * @param respawnAt the cell the hero was put back on (the entrance); must not be null
     * @throws NullPointerException if {@code cause} or {@code respawnAt} is null
     */
    public LifeLost(String gameId, int turn, LossCause cause, int livesLeft, Position respawnAt) {
        super(gameId, turn);
        this.cause = Objects.requireNonNull(cause, "cause");
        this.livesLeft = livesLeft;
        this.respawnAt = Objects.requireNonNull(respawnAt, "respawnAt");
    }

    /**
     * Returns why the life was lost.
     *
     * @return why the life was lost
     */
    public LossCause cause() {
        return cause;
    }

    /**
     * Returns the hero's lives after this loss; 0 means the game is lost.
     *
     * @return the hero's lives after this loss; 0 means the game is lost
     */
    public int livesLeft() {
        return livesLeft;
    }

    /**
     * Returns the cell the hero respawned on.
     *
     * @return the cell the hero respawned on
     */
    public Position respawnAt() {
        return respawnAt;
    }
}
