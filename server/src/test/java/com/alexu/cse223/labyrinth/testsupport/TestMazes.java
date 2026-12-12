package com.alexu.cse223.labyrinth.testsupport;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.HashMap;
import java.util.Map;

/**
 * Small fixed mazes for every role's tests. Each method returns a brand-new Maze, so tests never
 * share state. Cell characters: {@code # . S E O L}. Coordinates: x is the column, y is the row.
 *
 * <p>The mazes are built directly with the Maze constructor and are deliberately small, so some
 * of them are not meant to pass {@code MazeValidator}'s size rule (8 to 40 in both dimensions).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram —</p>
 */
public final class TestMazes {

    private TestMazes() {
    }

    /**
     * A straight corridor: ENTRANCE (1,1), WELL (4,1), EXIT (6,1). 8 columns by 3 rows.
     *
     * @return a new maze; the caller owns it
     */
    public static Maze corridorWithWell() {
        return fromRows("corridor-well",
                "########",
                "#S..O.E#",
                "########");
    }

    /**
     * A loophole pair at (3,1) and (5,1), with ENTRANCE (1,1) and EXIT (6,1). 8 columns by 4 rows.
     * Row 2 is open floor, so a hero can walk off a loophole and back onto it.
     *
     * @return a new maze; the caller owns it
     */
    public static Maze withLoopholePair() {
        return fromRows("loophole-pair",
                "########",
                "#S.L.LE#",
                "#......#",
                "########");
    }

    /**
     * An open room with no obstacles inside: ENTRANCE (1,1), EXIT (6,6). 8 by 8, with 34 FLOOR
     * cells (the 36 inner cells minus the entrance and the exit).
     *
     * @return a new maze; the caller owns it
     */
    public static Maze openRoom8x8() {
        return fromRows("open-room",
                "########",
                "#S.....#",
                "#......#",
                "#......#",
                "#......#",
                "#......#",
                "#.....E#",
                "########");
    }

    /**
     * The EXIT right next to the ENTRANCE: one RIGHT move from (1,1) onto (2,1) wins.
     * 8 columns by 4 rows.
     *
     * @return a new maze; the caller owns it
     */
    public static Maze exitNextToEntrance() {
        return fromRows("exit-next-to-entrance",
                "########",
                "#SE....#",
                "#......#",
                "########");
    }

    /**
     * Builds a maze from text rows, so a test can draw its own board in a few lines. If the rows
     * contain {@code L}, there must be exactly two of them and they become one loophole pair.
     *
     * @param id   the maze id
     * @param rows one String per row, all of the same length, using {@code # . S E O L}
     * @return a new maze
     * @throws IllegalArgumentException if a character is unknown, or the number of L cells is
     *                                  not 0 or 2, or the rows have different lengths
     */
    public static Maze fromRows(String id, String... rows) {
        CellType[][] cells = new CellType[rows.length][];
        Position first = null;
        Position second = null;
        for (int y = 0; y < rows.length; y++) {
            cells[y] = new CellType[rows[y].length()];
            for (int x = 0; x < rows[y].length(); x++) {
                char c = rows[y].charAt(x);
                cells[y][x] = switch (c) {
                    case '#' -> CellType.WALL;
                    case '.' -> CellType.FLOOR;
                    case 'S' -> CellType.ENTRANCE;
                    case 'E' -> CellType.EXIT;
                    case 'O' -> CellType.WELL;
                    case 'L' -> CellType.LOOPHOLE;
                    default -> throw new IllegalArgumentException("Unknown cell character: " + c);
                };
                if (c == 'L') {
                    if (first == null) {
                        first = new Position(x, y);
                    } else if (second == null) {
                        second = new Position(x, y);
                    } else {
                        throw new IllegalArgumentException("More than two L cells");
                    }
                }
            }
        }
        if ((first == null) != (second == null)) {
            throw new IllegalArgumentException("A loophole needs a partner: found exactly one L");
        }
        Map<Position, Position> pairs = new HashMap<>();
        if (first != null) {
            pairs.put(first, second);
        }
        return new Maze(id, cells, pairs);
    }
}
