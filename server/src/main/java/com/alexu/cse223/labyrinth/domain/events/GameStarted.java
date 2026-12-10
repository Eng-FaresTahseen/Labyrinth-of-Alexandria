package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;
import java.util.Objects;

/**
 * Published once when a game begins, and again when it is restarted. The HUD uses it to create
 * its state, or to overwrite it on a restart; it also learns the exits from here.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public class GameStarted extends GameEvent {

    private final int lives;
    private final Position hero;
    private final List<Position> exits;
    private final String levelId;

    /**
     * Creates a new {@code GameStarted}.
     *
     * @param gameId  the game
     * @param turn    the turn counter, 0 at the start
     * @param lives   the hero's starting lives
     * @param hero    the hero's starting position; must not be null
     * @param exits   every EXIT position in maze order; copied, must not be null
     * @param levelId the level's id; must not be null
     * @throws NullPointerException if {@code gameId}, {@code hero}, {@code exits} or {@code levelId} is null
     */
    public GameStarted(String gameId, int turn, int lives, Position hero, List<Position> exits, String levelId) {
        super(gameId, turn);
        this.lives = lives;
        this.hero = Objects.requireNonNull(hero, "hero");
        this.exits = List.copyOf(exits);
        this.levelId = Objects.requireNonNull(levelId, "levelId");
    }

    /**
     * Returns the hero's lives at the start.
     *
     * @return the hero's lives at the start
     */
    public int lives() {
        return lives;
    }

    /**
     * Returns the hero's starting position.
     *
     * @return the hero's starting position
     */
    public Position hero() {
        return hero;
    }

    /**
     * Returns an unmodifiable list of the EXIT positions, in maze order.
     *
     * @return an unmodifiable list of the EXIT positions, in maze order
     */
    public List<Position> exits() {
        return exits;
    }

    /**
     * Returns the id of the level the game plays on.
     *
     * @return the id of the level the game plays on
     */
    public String levelId() {
        return levelId;
    }
}
