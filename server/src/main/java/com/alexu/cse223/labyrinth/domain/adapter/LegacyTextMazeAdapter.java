package com.alexu.cse223.labyrinth.domain.adapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeSource;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Adapter: wraps LegacyTextMazeReader so the legacy .txt format speaks MazeSource (D12).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class LegacyTextMazeAdapter implements MazeSource {
    private final LegacyTextMazeReader reader;
    private final String resource;
    private final String id;

    public LegacyTextMazeAdapter(LegacyTextMazeReader reader, String resource) {
        this.reader = Objects.requireNonNull(reader, "reader must not be null");
        this.resource = Objects.requireNonNull(resource, "resource must not be null");
        this.id = idFromResource(resource);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public Maze load() {
        char[][] grid = reader.readGrid(resource);
        if (grid.length == 0 || grid[0].length == 0) {
            throw new InvalidMazeException("Legacy maze grid must not be empty");
        }

        int height = grid.length;
        int width = grid[0].length;
        MazeBuilder builder = new MazeBuilder().id(id).name(id).size(width, height);
        Map<Character, List<Position>> loopholes = new HashMap<>();

        for (int y = 0; y < height; y++) {
            if (grid[y].length != width) {
                throw new InvalidMazeException("Legacy maze rows must all have the same width");
            }
            for (int x = 0; x < width; x++) {
                char symbol = grid[y][x];
                Position position = new Position(x, y);
                CellType type = typeFor(symbol);
                builder.cell(position, type);
                if (isLoopholeLetter(symbol)) {
                    loopholes.computeIfAbsent(symbol, ignored -> new ArrayList<>()).add(position);
                }
            }
        }

        for (Map.Entry<Character, List<Position>> entry : loopholes.entrySet()) {
            List<Position> pair = entry.getValue();
            if (pair.size() != 2) {
                throw new InvalidMazeException(
                        "Legacy loophole letter '" + entry.getKey() + "' must appear exactly twice");
            }
            builder.linkLoopholes(pair.get(0), pair.get(1));
        }

        return builder.build();
    }

    private static CellType typeFor(char symbol) {
        return switch (symbol) {
            case '#' -> CellType.WALL;
            case '.' -> CellType.FLOOR;
            case 'S' -> CellType.ENTRANCE;
            case 'E' -> CellType.EXIT;
            case 'O' -> CellType.WELL;
            default -> {
                if (isLoopholeLetter(symbol)) {
                    yield CellType.LOOPHOLE;
                }
                throw new InvalidMazeException("Unknown legacy maze cell symbol: " + symbol);
            }
        };
    }

    private static boolean isLoopholeLetter(char symbol) {
        return symbol >= 'A' && symbol <= 'Z'
                && symbol != 'S' && symbol != 'E' && symbol != 'O';
    }

    private static String idFromResource(String resource) {
        int filenameStart = resource.lastIndexOf('/') + 1;
        String filename = resource.substring(filenameStart);
        int extensionStart = filename.lastIndexOf('.');
        String id = extensionStart > 0 ? filename.substring(0, extensionStart) : filename;
        if (id.isBlank()) {
            throw new IllegalArgumentException("Resource must include a maze filename");
        }
        return id;
    }
}
