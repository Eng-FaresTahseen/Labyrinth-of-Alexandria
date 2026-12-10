package com.alexu.cse223.labyrinth.domain.model;

import java.util.Objects;

/**
 * A gem lying on a FLOOR cell; created only by InhabitantFactory.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */

public class Gem {

    private final Position position;

    /**
     * Creates a gem on the given cell.
     *
     * @param position where the gem lies; must not be null
     * @throws NullPointerException if {@code position} is null
     */
    public Gem(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    /**
     * Returns the cell the gem lies on; it never changes.
     *
     * @return the cell the gem lies on; it never changes
     */
    public Position position() {
        return position;
    }
}
