package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The grid of cells plus loophole pairs. Built only by MazeBuilder.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */

public class Maze {

    private final String id;
    private final int width;
    private final int height;
    private final CellType[][] cells;
    private final Map<Position, Position> loopholePairs;
    private final Position entrance;
    private final List<Position> exits;

    /**
     * Creates a maze from a grid and its loophole pairs.
     *
     * @param id            the maze id (for example "upper-gallery"); must not be null
     * @param cells         the grid, one inner array per row; must be non-empty and rectangular
     * @param loopholePairs loophole pairs keyed by position; must not be null, may be empty
     * @throws NullPointerException     if an argument or a cell is null
     * @throws IllegalArgumentException if the grid is empty or its rows have different lengths
     */
    public Maze(String id, CellType[][] cells, Map<Position, Position> loopholePairs) {
        this.id = Objects.requireNonNull(id, "id");
        Objects.requireNonNull(cells, "cells");
        Objects.requireNonNull(loopholePairs, "loopholePairs");
        if (cells.length == 0 || cells[0].length == 0) {
            throw new IllegalArgumentException("A maze needs at least one row and one column");
        }
        this.height = cells.length;
        this.width = cells[0].length;
        this.cells = new CellType[height][];
        for (int y = 0; y < height; y++) {
            if (cells[y].length != width) {
                throw new IllegalArgumentException("Row " + y + " has length " + cells[y].length
                        + " but the first row has length " + width);
            }
            this.cells[y] = cells[y].clone();
            for (CellType c : this.cells[y]) {
                Objects.requireNonNull(c, "cell");
            }
        }
        Map<Position, Position> both = new HashMap<>();
        for (Map.Entry<Position, Position> e : loopholePairs.entrySet()) {
            both.put(e.getKey(), e.getValue());
            both.put(e.getValue(), e.getKey());
        }
        this.loopholePairs = Collections.unmodifiableMap(both);

        Position foundEntrance = null;
        List<Position> foundExits = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (this.cells[y][x] == CellType.ENTRANCE && foundEntrance == null) {
                    foundEntrance = new Position(x, y);
                } else if (this.cells[y][x] == CellType.EXIT) {
                    foundExits.add(new Position(x, y));
                }
            }
        }
        this.entrance = foundEntrance;
        this.exits = Collections.unmodifiableList(foundExits);
    }

    /**
     * Returns the maze id, used by the catalogue to find the template.
     *
     * @return the maze id, used by the catalogue to find the template
     */
    public String id() {
        return id;
    }

    /**
     * Returns the number of columns (W).
     *
     * @return the number of columns (W)
     */
    public int width() {
        return width;
    }

    /**
     * Returns the number of rows (H).
     *
     * @return the number of rows (H)
     */
    public int height() {
        return height;
    }

    /**
     * Returns the type of one cell.
     *
     * @param p a position inside the grid
     * @return the cell type at {@code p}
     * @throws IllegalArgumentException if {@code p} is outside the grid; call
     *                                  {@link #isInside(Position)} first when unsure
     */
    public CellType cellAt(Position p) {
        if (!isInside(p)) {
            throw new IllegalArgumentException("Position outside the maze: " + p);
        }
        return cells[p.y()][p.x()];
    }

    /**
     * Tells whether a position lies on the grid.
     *
     * @param p the position to test; must not be null
     * @return true when {@code 0 <= x < width} and {@code 0 <= y < height}
     */
    public boolean isInside(Position p) {
        return p.x() >= 0 && p.x() < width && p.y() >= 0 && p.y() < height;
    }

    /**
     * Tells whether the hero may step onto a cell: it is inside the grid and is not a WALL.
     *
     * @param p the position to test; must not be null
     * @return false for a WALL or for a position outside the grid, true otherwise
     */
    public boolean isWalkable(Position p) {
        return isInside(p) && cells[p.y()][p.x()] != CellType.WALL;
    }

    /**
     * Returns the cell where the hero starts and respawns.
     *
     * @return the ENTRANCE position; a validated maze has exactly one
     * @throws IllegalStateException if the maze has no ENTRANCE (only possible for an unvalidated maze)
     */
    public Position entrance() {
        if (entrance == null) {
            throw new IllegalStateException("Maze " + id + " has no ENTRANCE");
        }
        return entrance;
    }

    /**
     * Returns every EXIT cell in row-major order (row by row, then column by column).
     *
     * @return an unmodifiable list; a validated maze has at least one element
     */
    public List<Position> exits() {
        return exits;
    }

    /**
     * Returns the other end of a loophole pair. Works from either end.
     *
     * @param p a position holding a LOOPHOLE that has a partner
     * @return the partner position
     * @throws IllegalArgumentException if {@code p} is not a paired loophole
     */
    public Position loopholePartner(Position p) {
        Position partner = loopholePairs.get(p);
        if (partner == null) {
            throw new IllegalArgumentException("No loophole partner for " + p);
        }
        return partner;
    }

    /**
     * Lists every FLOOR cell in row-major order (row by row, then column by column).
     *
     * @return a new, modifiable list of the FLOOR positions; empty if there are none
     */
    public List<Position> freeFloorCells() {
        List<Position> result = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (cells[y][x] == CellType.FLOOR) {
                    result.add(new Position(x, y));
                }
            }
        }
        return result;
    }

    /**
     * Makes an independent deep copy of this maze (Prototype).
     *
     * @return a new Maze with the same id, cells and loophole pairs, sharing no mutable
     *         state with this one
     */
    public Maze copy() {
        return new Maze(id, cells, loopholePairs);
    }

    /**
     * Returns the entrance cell; an alias of {@code entrance()} kept for callers that prefer the longer name.
     *
     * @return the single ENTRANCE cell where the hero starts and respawns
     */
    public Position entrancePosition() {
        return entrance;
    }
}