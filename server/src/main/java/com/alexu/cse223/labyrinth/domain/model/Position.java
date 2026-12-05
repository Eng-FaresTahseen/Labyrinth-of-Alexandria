package com.alexu.cse223.labyrinth.domain.model;

/**
 * Immutable grid coordinate (x = column, y = row, y grows downwards).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public record Position(int x, int y) {
    // TODO: public Position step(Direction d), public int manhattanTo(Position other)
}
