package com.alexu.cse223.labyrinth.domain.model;

/**
 * Exactly one of the six cell types (no EMPTY: see design decision D9).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public enum CellType {
    /** Solid rock: nobody may enter it. */
    WALL,
    /** Plain gallery floor: the only cell type where gems appear and enemies walk. */
    FLOOR,
    /** The single start cell; the hero respawns here after losing a life. */
    ENTRANCE,
    /** A way out: the hero stepping on it wins the game. */
    EXIT,
    /** An unlit shaft: the hero who steps into it loses a life. */
    WELL,
    /** A collapsed passage that teleports the hero to its paired loophole. */
    LOOPHOLE
}
