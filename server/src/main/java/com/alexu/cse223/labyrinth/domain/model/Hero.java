package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;

/**
 * The player's character: a position on the maze and a number of lives.
 *
 * <p>Hero only holds state and enforces the life limits. It does not decide when a life is
 * lost or gained; the engine does that and calls the methods below. A new hero starts with
 * {@link #START_LIVES} lives and can never hold more than {@link #MAX_LIVES}.
 * 
 * <p>Owner: Role 1 (Model + Events)</p>
 */
public class Hero {

    /** Lives a hero has at the start of a game (spec: 3). */
    public static final int START_LIVES = 3;

    /** Most lives a hero can hold; gems above this limit give nothing (spec: 5). */
    public static final int MAX_LIVES = 5;

    private Position position;
    private int lives;

    /**
     * Creates a hero with {@link #START_LIVES} lives standing on the given cell.
     *
     * @param start where the hero begins, normally {@code maze.entrance()}; must not be null
     * @throws NullPointerException if {@code start} is null
     */
    public Hero(Position start) {
        this.position = Objects.requireNonNull(start, "start");
        this.lives = START_LIVES;
    }

    /**
     * Returns the cell the hero is standing on.
     *
     * @return the cell the hero is standing on
     */
    public Position position() {
        return position;
    }

    /**
     * Returns the lives left, always between 0 and {@link #MAX_LIVES}.
     *
     * @return the lives left, always between 0 and {@link #MAX_LIVES}
     */
    public int lives() {
        return lives;
    }

    /**
     * Places the hero on a cell. Does no checking: the engine has already validated the
     * move, and a loophole teleport also uses this method.
     *
     * @param target the new position; must not be null
     * @throws NullPointerException if {@code target} is null
     */
    public void moveTo(Position target) {
        this.position = Objects.requireNonNull(target, "target");
    }

    /**
     * Removes one life, never going below 0. Calling it on a hero with 0 lives has no effect.
     * It does not move the hero; the engine calls {@link #respawnAt(Position)} separately.
     */
    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    /**
     * Adds one life, never above {@link #MAX_LIVES}. Has no effect when the hero already has 5.
     */
    public void gainLife() {
        lives = Math.min(lives + 1, MAX_LIVES);
    }

    /**
     * Puts the hero back on the given cell after losing a life. It changes only the position
     * and leaves the lives alone, so the engine calls {@link #loseLife()} first.
     *
     * @param entrance where the hero comes back, normally {@code maze.entrance()}; must not be null
     * @throws NullPointerException if {@code entrance} is null
     */
    public void respawnAt(Position entrance) {
        this.position = Objects.requireNonNull(entrance, "entrance");
    }

    /**
     * Returns true while the hero has at least one life; false once lives reach 0.
     *
     * @return true while the hero has at least one life; false once lives reach 0
     */
    public boolean isAlive() {
        return lives > 0;
    }
}
