package com.alexu.cse223.labyrinth.domain.model;

/**
 * Exactly one of the six cell types (no EMPTY: see design decision D9).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public enum CellType {
    WALL, FLOOR, ENTRANCE, EXIT, WELL, LOOPHOLE
}
