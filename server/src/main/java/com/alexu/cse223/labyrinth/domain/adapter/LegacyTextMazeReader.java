package com.alexu.cse223.labyrinth.domain.adapter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;

/**
 * Adaptee: reads a legacy .txt maze into a raw char grid (comment lines start with ';').
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class LegacyTextMazeReader {

    /** Creates the LegacyTextMazeReader with its default settings; it keeps no state outside its own fields. */
    public LegacyTextMazeReader() {
    }

    /**
     * Reads a legacy maze resource into a raw character grid, omitting lines that start with
     * {@code ;}.
     *
     * @param resource absolute classpath resource name
     * @return the resource's rows as a two-dimensional character array
     * @throws NullPointerException if {@code resource} is null
     * @throws InvalidMazeException if the resource is missing, unreadable, or contains no rows
     */
    public char[][] readGrid(String resource) {
        Objects.requireNonNull(resource, "resource must not be null");
        InputStream resourceStream = LegacyTextMazeReader.class.getResourceAsStream(resource);
        if (resourceStream == null) {
            throw new InvalidMazeException("Maze resource not found: " + resource);
        }

        List<String> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resourceStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(";")) {
                    rows.add(line);
                }
            }
        } catch (IOException exception) {
            throw new InvalidMazeException(
                    "Could not read maze resource " + resource + ": " + exception.getMessage());
        }

        if (rows.isEmpty()) {
            throw new InvalidMazeException("Maze resource contains no grid rows: " + resource);
        }

        char[][] grid = new char[rows.size()][];
        for (int row = 0; row < rows.size(); row++) {
            grid[row] = rows.get(row).toCharArray();
        }
        return grid;
    }
}
