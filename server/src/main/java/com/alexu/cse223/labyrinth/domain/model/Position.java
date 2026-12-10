package com.alexu.cse223.labyrinth.domain.model;

/**
 * Immutable grid coordinate (x = column, y = row, y grows downwards).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 *
 * @param x the column, starting at 0 on the left
 * @param y the row, starting at 0 at the top; UP is y - 1
 */
public record Position(int x, int y) {

    /**
     * Returns the neighbouring position one step away. No bounds check: the result
     * may lie outside the maze, so callers must ask Maze.isInside before using it.
     *
     * @param d the direction to step in, must not be null
     * @return a new Position moved by d.dx() and d.dy()
     */
    public Position step(Direction d) {
        return new Position(x + d.dx(), y + d.dy());
    }

    /**
     * Returns the row of this cell.
     *
     * @return the row index, the same value as {@code y()}
     */
    public int row() {
        return y;
    }

    /**
     * Returns the column of this cell.
     *
     * @return the column index, the same value as {@code x()}
     */
    public int column() {
        return x;
    }

    /**
     * Returns the Manhattan distance |dx| + |dy| to another position.
     *
     * @param o the other position, must not be null
     * @return a non-negative distance; 0 only when both positions are equal
     */
    public int manhattanTo(Position o) {
        return Math.abs(x - o.x) + Math.abs(y - o.y);
    }
}
