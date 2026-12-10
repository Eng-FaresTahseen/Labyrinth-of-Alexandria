package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;

/**
 * A guardian that patrols the maze. Touching the hero costs her a life.
 * 
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 *
 * <p>An Enemy only stores where it is and where it started. It never decides where to go: the level's
 * {@link EnemyMovementStrategy} returns the next position and the engine calls
 * {@link #moveTo(Position)}. The id is unique inside one game and gives the engine a stable
 * order to move the enemies in, which keeps a seeded game replayable.
 * 
 */
public class Enemy {

    private final int id;
    private final Position home;
    private Position position;

    /**
     * Creates an enemy standing on the given cell.
     *
     * @param id       number that identifies this enemy inside its game
     * @param position where the enemy starts; also remembered as its home cell; must not be null
     * @throws NullPointerException if {@code position} is null
     */
    public Enemy(int id, Position position) {
        this.id = id;
        this.position = Objects.requireNonNull(position, "position");
        this.home = position;
    }

    /**
     * Returns the cell the enemy was created on. It never changes, and the enemy goes back
     * to it whenever the hero loses a life (D27).
     *
     * @return the enemy's spawn cell
     */
    public Position home() {
        return home;
    }

    /**
     * Puts the enemy back on its spawn cell. Spawn cells are distinct FLOOR cells, so after every
     * enemy of a game has returned home no two of them share a cell and none stands on the
     * ENTRANCE, where the hero respawns.
     */
    public void returnHome() {
        this.position = home;
    }

    /**
     * Returns the id given at construction; it never changes.
     *
     * @return the id given at construction; it never changes
     */
    public int id() {
        return id;
    }

    /**
     * Returns the cell the enemy is standing on.
     *
     * @return the cell the enemy is standing on
     */
    public Position position() {
        return position;
    }

    /**
     * Places the enemy on a cell. Does no checking: the strategy has already chosen a legal
     * cell (FLOOR, not occupied by another enemy), and staying in place is done by passing
     * the current position.
     *
     * @param target the new position; must not be null
     * @throws NullPointerException if {@code target} is null
     */
    public void moveTo(Position target) {
        this.position = Objects.requireNonNull(target, "target");
    }
}