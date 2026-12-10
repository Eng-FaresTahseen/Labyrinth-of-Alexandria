package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MazeTest {

    // 8 columns x 4 rows. Loophole pair: (3,1) <-> (5,1). Well at (3,2). Exit at (6,1).
    private static final String[] ROWS = {
            "########",
            "#S.L.LE#",
            "#..O...#",
            "########"
    };

    private static final Position LOOP_A = new Position(3, 1);
    private static final Position LOOP_B = new Position(5, 1);

    private static CellType[][] grid(String... rows) {
        CellType[][] cells = new CellType[rows.length][];
        for (int y = 0; y < rows.length; y++) {
            cells[y] = new CellType[rows[y].length()];
            for (int x = 0; x < rows[y].length(); x++) {
                cells[y][x] = switch (rows[y].charAt(x)) {
                    case '#' -> CellType.WALL;
                    case '.' -> CellType.FLOOR;
                    case 'S' -> CellType.ENTRANCE;
                    case 'E' -> CellType.EXIT;
                    case 'O' -> CellType.WELL;
                    case 'L' -> CellType.LOOPHOLE;
                    default -> throw new IllegalArgumentException("bad char in test maze");
                };
            }
        }
        return cells;
    }

    private static Maze sample() {
        Map<Position, Position> pairs = new HashMap<>();
        pairs.put(LOOP_A, LOOP_B);
        return new Maze("sample", grid(ROWS), pairs);
    }

    @Test
    void dimensionsAndId() {
        Maze m = sample();
        assertEquals("sample", m.id());
        assertEquals(8, m.width());
        assertEquals(4, m.height());
    }

    @Test
    void cellAt_usesXAsColumnAndYAsRow() {
        Maze m = sample();
        assertEquals(CellType.ENTRANCE, m.cellAt(new Position(1, 1)));
        assertEquals(CellType.WELL, m.cellAt(new Position(3, 2)));
        assertEquals(CellType.WALL, m.cellAt(new Position(0, 0)));
    }

    @Test
    void cellAt_outsideThrows() {
        assertThrows(IllegalArgumentException.class, () -> sample().cellAt(new Position(8, 0)));
    }

    @Test
    void isInside_coversAllFourEdges() {
        Maze m = sample();
        assertTrue(m.isInside(new Position(0, 0)));
        assertTrue(m.isInside(new Position(7, 3)));
        assertFalse(m.isInside(new Position(-1, 0)));
        assertFalse(m.isInside(new Position(0, -1)));
        assertFalse(m.isInside(new Position(8, 0)));
        assertFalse(m.isInside(new Position(0, 4)));
    }

    @Test
    void isWalkable_isFalseOnlyForWallAndOutside() {
        Maze m = sample();
        assertFalse(m.isWalkable(new Position(0, 0)));      // WALL
        assertFalse(m.isWalkable(new Position(-1, 1)));     // outside
        assertTrue(m.isWalkable(new Position(2, 1)));       // FLOOR
        assertTrue(m.isWalkable(new Position(3, 2)));       // WELL
        assertTrue(m.isWalkable(LOOP_A));                   // LOOPHOLE
        assertTrue(m.isWalkable(new Position(6, 1)));       // EXIT
    }

    @Test
    void entranceAndExits() {
        Maze m = sample();
        assertEquals(new Position(1, 1), m.entrance());
        assertEquals(List.of(new Position(6, 1)), m.exits());
    }

    @Test
    void exits_areInRowMajorOrderAndReadOnly() {
        Maze m = new Maze("two-exits", grid(
                "####",
                "#SE#",
                "#E.#"), new HashMap<>());
        assertEquals(List.of(new Position(2, 1), new Position(1, 2)), m.exits());
        assertThrows(UnsupportedOperationException.class, () -> m.exits().clear());
    }

    @Test
    void entrance_missingThrows() {
        Maze m = new Maze("no-entrance", grid("###", "#.#"), new HashMap<>());
        assertThrows(IllegalStateException.class, m::entrance);
    }

    @Test
    void loopholePartner_worksFromBothEnds() {
        Maze m = sample();
        assertEquals(LOOP_B, m.loopholePartner(LOOP_A));
        assertEquals(LOOP_A, m.loopholePartner(LOOP_B));
    }

    @Test
    void loopholePartner_onOrdinaryCellThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> sample().loopholePartner(new Position(2, 1)));
    }

    @Test
    void freeFloorCells_areRowMajorAndOnlyFloor() {
        List<Position> expected = List.of(
                new Position(2, 1), new Position(4, 1),
                new Position(1, 2), new Position(2, 2),
                new Position(4, 2), new Position(5, 2), new Position(6, 2));
        assertEquals(expected, sample().freeFloorCells());
    }

    @Test
    void constructor_rejectsRaggedGrid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Maze("bad", grid("####", "###"), new HashMap<>()));
    }

    @Test
    void constructor_rejectsEmptyGrid() {
        assertThrows(IllegalArgumentException.class,
                () -> new Maze("bad", new CellType[0][0], new HashMap<>()));
    }

    @Test
    void constructor_copiesItsInput() {
        CellType[][] cells = grid(ROWS);
        Map<Position, Position> pairs = new HashMap<>();
        pairs.put(LOOP_A, LOOP_B);
        Maze m = new Maze("c", cells, pairs);

        cells[1][2] = CellType.WALL;     // change the caller's array afterwards
        pairs.clear();

        assertEquals(CellType.FLOOR, m.cellAt(new Position(2, 1)));
        assertEquals(LOOP_B, m.loopholePartner(LOOP_A));
    }

    @Test
    void copy_isAnIndependentEqualMaze() {
        Maze original = sample();
        Maze copy = original.copy();

        assertNotSame(original, copy);
        assertEquals(original.id(), copy.id());
        assertEquals(original.width(), copy.width());
        assertEquals(original.height(), copy.height());
        assertEquals(original.entrance(), copy.entrance());
        assertEquals(original.exits(), copy.exits());
        assertEquals(original.freeFloorCells(), copy.freeFloorCells());
        assertEquals(LOOP_B, copy.loopholePartner(LOOP_A));
        assertEquals(LOOP_A, copy.loopholePartner(LOOP_B));
    }
    
    @Test
    void constructor_rejectsGridWhoseFirstRowIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new Maze("bad", new CellType[][] { new CellType[0] }, new HashMap<>()));
    }
}