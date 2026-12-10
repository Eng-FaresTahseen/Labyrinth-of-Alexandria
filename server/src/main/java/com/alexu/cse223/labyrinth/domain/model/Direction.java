package com.alexu.cse223.labyrinth.domain.model;

/**
 * The four directions the hero can move in; dx()/dy() give the step.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public enum Direction {
    /** One row up (y - 1). */
    UP(0, -1),
    /** One row down (y + 1). */
    DOWN(0, 1),
    /** One column to the left (x - 1). */
    LEFT(-1, 0),
    /** One column to the right (x + 1). */
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }

    /**
     * Returns the change in column when moving one step in this direction (-1, 0 or +1).
     *
     * @return the change in column when moving one step in this direction (-1, 0 or +1)
     */
    public int dx() { return dx; }

    /**
     * Returns the change in row; UP is -1 because rows are numbered from the top.
     *
     * @return the change in row; UP is -1 because rows are numbered from the top
     */
    public int dy() { return dy; }
}
