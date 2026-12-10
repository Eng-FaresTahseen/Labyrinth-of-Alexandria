package com.alexu.cse223.labyrinth.domain.events;

/**
 * Published when the hero picks up a gem.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GemCollected extends GameEvent {

    private final int lives;
    private final int gemsCollected;

    /**
     * Creates a new {@code GemCollected}.
     *
     * @param gameId        the game
     * @param turn          the turn counter
     * @param lives         the hero's lives after the pick-up (never above the cap of 5)
     * @param gemsCollected the total number of gems collected so far, including this one
     */
    public GemCollected(String gameId, int turn, int lives, int gemsCollected) {
        super(gameId, turn);
        this.lives = lives;
        this.gemsCollected = gemsCollected;
    }

    /**
     * Returns the hero's lives after the pick-up.
     *
     * @return the hero's lives after the pick-up
     */
    public int lives() {
        return lives;
    }

    /**
     * Returns the total gems collected so far.
     *
     * @return the total gems collected so far
     */
    public int gemsCollected() {
        return gemsCollected;
    }
}
