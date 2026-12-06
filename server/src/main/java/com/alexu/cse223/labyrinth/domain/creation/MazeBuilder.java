package com.alexu.cse223.labyrinth.domain.creation;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Builds a Maze cell by cell; build() runs MazeValidator.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class MazeBuilder {
    private final MazeValidator validator = new MazeValidator();
    private final Map<Position, CellType> cells = new HashMap<>();
    private final Map<Position, Position> loopholePartners = new HashMap<>();
    private String name;
    private String id;
    private int width;
    private int height;

    public MazeBuilder() {
    }

    public MazeBuilder name(String name) {
        this.name = name;
        return this;
    }

    public MazeBuilder id(String id) {
        this.id = id;
        return this;
    }

    public MazeBuilder size(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Maze width and height must be positive");
        }
        for (Position position : cells.keySet()) {
            requireInside(position, width, height);
        }
        for (Position position : loopholePartners.keySet()) {
            requireInside(position, width, height);
        }
        this.width = width;
        this.height = height;
        return this;
    }

    public MazeBuilder cell(Position position, CellType type) {
        Objects.requireNonNull(position, "position must not be null");
        Objects.requireNonNull(type, "cell type must not be null");
        requireInside(position, width, height);
        cells.put(position, type);
        return this;
    }

    public MazeBuilder linkLoopholes(Position a, Position b) {
        Objects.requireNonNull(a, "first loophole position must not be null");
        Objects.requireNonNull(b, "second loophole position must not be null");
        requireInside(a, width, height);
        requireInside(b, width, height);
        if (a.equals(b)) {
            throw new IllegalArgumentException("A loophole cannot be paired with itself");
        }
        if (loopholePartners.containsKey(a) || loopholePartners.containsKey(b)) {
            throw new IllegalArgumentException("A loophole position can have only one partner");
        }
        loopholePartners.put(a, b);
        loopholePartners.put(b, a);
        return this;
    }

    public Maze build() throws InvalidMazeException {
        if (id == null || id.isBlank()) {
            throw new InvalidMazeException("Maze id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidMazeException("Maze name must not be blank");
        }
        if (width < 1 || height < 1) {
            throw new InvalidMazeException("Maze dimensions must be positive");
        }

        CellType[][] grid = new CellType[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = CellType.WALL;
            }
        }
        for (Map.Entry<Position, CellType> entry : cells.entrySet()) {
            Position position = entry.getKey();
            grid[position.y()][position.x()] = entry.getValue();
        }

        Maze maze = new NamedMaze(id, name, grid, loopholePartners);
        validator.validate(maze);
        return maze;
    }

    public static final class NamedMaze extends Maze {
        private final String name;

        private NamedMaze(String id, String name, CellType[][] grid,
                          Map<Position, Position> loopholePartners) {
            super(id, grid, loopholePartners);
            this.name = name;
        }

        public String name() {
            return name;
        }

        @Override
        public Maze copy() {
            return new NamedMaze(id(), name, copyGrid(), loopholePairsSnapshot());
        }

        private CellType[][] copyGrid() {
            CellType[][] grid = new CellType[height()][];
            for (int y = 0; y < height(); y++) {
                grid[y] = new CellType[width()];
                for (int x = 0; x < width(); x++) {
                    grid[y][x] = cellAt(new Position(x, y));
                }
            }
            return grid;
        }

        private Map<Position, Position> loopholePairsSnapshot() {
            Map<Position, Position> pairs = new HashMap<>();
            for (int y = 0; y < height(); y++) {
                for (int x = 0; x < width(); x++) {
                    Position position = new Position(x, y);
                    if (cellAt(position) == CellType.LOOPHOLE) {
                        try {
                            pairs.put(position, loopholePartner(position));
                        } catch (IllegalArgumentException ignored) {
                            // Validation rejects this maze before it can be catalogued.
                        }
                    }
                }
            }
            return pairs;
        }
    }

    private static void requireInside(Position position, int width, int height) {
        if (position.x() < 0 || position.x() >= width || position.y() < 0 || position.y() >= height) {
            throw new IllegalArgumentException("Position is outside the configured maze size: " + position);
        }
    }
}
