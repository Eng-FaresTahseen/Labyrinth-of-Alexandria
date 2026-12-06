package com.alexu.cse223.labyrinth.domain.adapter;

import java.io.InputStream;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeSource;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Loads and validates a maze from a JSON classpath resource. The resource format is documented in
 * {@code docs/team/maze-format.md}.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class JsonMazeSource implements MazeSource {
    private final String resource;
    private final String document;

    /**
     * Creates a source for one JSON maze resource.
     *
     * @param resource absolute classpath resource name
     * @throws NullPointerException if {@code resource} is null
     * @throws InvalidMazeException if the resource is missing or cannot be read
     */
    public JsonMazeSource(String resource) {
        this.resource = Objects.requireNonNull(resource, "resource must not be null");
        this.document = readDocument();
    }

    /**
     * Returns the maze id declared in the JSON document.
     *
     * @return the non-blank maze id
     * @throws InvalidMazeException if the document has no non-blank {@code id}
     */
    @Override
    public String id() {
        return requiredText("id");
    }

    /**
     * Parses the JSON rows and loophole pairs, then builds and validates the maze.
     *
     * @return the validated maze described by this resource
     * @throws InvalidMazeException if the document is malformed or describes an invalid maze
     */
    @Override
    public Maze load() {
        String id = requiredText("id");
        String name = requiredText("name");
        java.util.List<String> rows = readRows();
        if (rows.isEmpty()) {
            throw invalid("Maze rows must be a non-empty array");
        }

        int height = rows.size();
        String firstRow = rows.get(0);
        int width = firstRow.length();
        if (width == 0) {
            throw invalid("Maze rows must not be empty");
        }

        MazeBuilder builder = new MazeBuilder().id(id).name(name).size(width, height);
        for (int y = 0; y < height; y++) {
            String row = rows.get(y);
            if (row.length() != width) {
                throw invalid("Maze rows must all have the same width");
            }
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                builder.cell(position, typeFor(row.charAt(x)));
            }
        }

        for (String[] pair : readLoopholes()) {
            builder.linkLoopholes(
                    new Position(Integer.parseInt(pair[0]), Integer.parseInt(pair[1])),
                    new Position(Integer.parseInt(pair[2]), Integer.parseInt(pair[3])));
        }
        return builder.build();
    }

    private String readDocument() {
        InputStream resourceStream = JsonMazeSource.class.getResourceAsStream(resource);
        if (resourceStream == null) {
            throw invalid("Maze resource not found: " + resource);
        }
        try (InputStream input = resourceStream) {
            return new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException exception) {
            throw invalid("Could not read maze resource " + resource + ": " + exception.getMessage());
        }
    }

    private String requiredText(String field) {
        Matcher matcher = Pattern.compile("\"" + field + "\"\\s*:\\s*\"([^\"]*)\"")
                .matcher(document);
        if (!matcher.find()) {
            throw invalid("Maze field '" + field + "' must be non-empty text");
        }
        String value = matcher.group(1);
        if (value.isBlank()) {
            throw invalid("Maze field '" + field + "' must be non-empty text");
        }
        return value;
    }

    private java.util.List<String> readRows() {
        Matcher section = Pattern.compile("\"rows\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL)
                .matcher(document);
        if (!section.find()) {
            return java.util.List.of();
        }
        java.util.List<String> rows = new java.util.ArrayList<>();
        Matcher row = Pattern.compile("\"([^\"]*)\"").matcher(section.group(1));
        while (row.find()) {
            rows.add(row.group(1));
        }
        return rows;
    }

    private java.util.List<String[]> readLoopholes() {
        java.util.List<String[]> pairs = new java.util.ArrayList<>();
        Matcher pair = Pattern.compile(
                "\\{\\s*\"a\"\\s*:\\s*\\[\\s*(-?\\d+)\\s*,\\s*(-?\\d+)\\s*\\]\\s*,\\s*"
                        + "\"b\"\\s*:\\s*\\[\\s*(-?\\d+)\\s*,\\s*(-?\\d+)\\s*\\]\\s*\\}",
                Pattern.DOTALL).matcher(document);
        while (pair.find()) {
            pairs.add(new String[] {
                    pair.group(1), pair.group(2), pair.group(3), pair.group(4)
            });
        }
        return pairs;
    }

    private static CellType typeFor(char symbol) {
        return switch (symbol) {
            case '#' -> CellType.WALL;
            case '.' -> CellType.FLOOR;
            case 'S' -> CellType.ENTRANCE;
            case 'E' -> CellType.EXIT;
            case 'O' -> CellType.WELL;
            case 'L' -> CellType.LOOPHOLE;
            default -> throw invalid("Unknown maze cell symbol: " + symbol);
        };
    }

    private static InvalidMazeException invalid(String message) {
        return new InvalidMazeException(message);
    }
}
