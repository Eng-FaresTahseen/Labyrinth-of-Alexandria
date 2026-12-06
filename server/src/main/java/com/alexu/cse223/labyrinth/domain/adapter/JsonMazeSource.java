package com.alexu.cse223.labyrinth.domain.adapter;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.creation.MazeSource;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Loads a maze from mazes/*.json (format: docs/team/maze-format.md).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class JsonMazeSource implements MazeSource {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String resource;
    private final JsonNode document;

    public JsonMazeSource(String resource) {
        this.resource = Objects.requireNonNull(resource, "resource must not be null");
        this.document = readDocument();
    }

    @Override
    public String id() {
        return requiredText(document, "id");
    }

    @Override
    public Maze load() {
        String id = requiredText(document, "id");
        String name = requiredText(document, "name");
        JsonNode rows = document.get("rows");
        if (rows == null || !rows.isArray() || rows.isEmpty()) {
            throw invalid("Maze rows must be a non-empty array");
        }

        int height = rows.size();
        String firstRow = requiredRow(rows.get(0));
        int width = firstRow.length();
        if (width == 0) {
            throw invalid("Maze rows must not be empty");
        }

        MazeBuilder builder = new MazeBuilder().id(id).name(name).size(width, height);
        for (int y = 0; y < height; y++) {
            String row = requiredRow(rows.get(y));
            if (row.length() != width) {
                throw invalid("Maze rows must all have the same width");
            }
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                builder.cell(position, typeFor(row.charAt(x)));
            }
        }

        JsonNode loopholes = document.get("loopholes");
        if (loopholes != null) {
            if (!loopholes.isArray()) {
                throw invalid("Maze loopholes must be an array");
            }
            for (JsonNode pair : loopholes) {
                Position first = readPosition(pair.get("a"));
                Position second = readPosition(pair.get("b"));
                builder.linkLoopholes(first, second);
            }
        }
        return builder.build();
    }

    private JsonNode readDocument() {
        InputStream resourceStream = JsonMazeSource.class.getResourceAsStream(resource);
        if (resourceStream == null) {
            throw invalid("Maze resource not found: " + resource);
        }
        try (InputStream input = resourceStream) {
            JsonNode parsed = OBJECT_MAPPER.readTree(input);
            if (parsed == null || !parsed.isObject()) {
                throw invalid("Maze resource must contain a JSON object");
            }
            return parsed;
        } catch (IOException exception) {
            throw invalid("Could not read maze resource " + resource + ": " + exception.getMessage());
        }
    }

    private static String requiredText(JsonNode object, String field) {
        JsonNode value = object.get(field);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw invalid("Maze field '" + field + "' must be non-empty text");
        }
        return value.asText();
    }

    private static String requiredRow(JsonNode value) {
        if (value == null || !value.isTextual()) {
            throw invalid("Each maze row must be text");
        }
        return value.asText();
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

    private static Position readPosition(JsonNode value) {
        if (value == null
                || !value.isArray()
                || value.size() != 2
                || !value.get(0).canConvertToInt()
                || !value.get(1).canConvertToInt()) {
            throw invalid("Loophole positions must be [x, y] integer arrays");
        }
        return new Position(value.get(0).asInt(), value.get(1).asInt());
    }

    private static InvalidMazeException invalid(String message) {
        return new InvalidMazeException(message);
    }
}
