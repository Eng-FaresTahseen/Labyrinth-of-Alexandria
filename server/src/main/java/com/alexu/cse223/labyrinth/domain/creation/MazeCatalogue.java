package com.alexu.cse223.labyrinth.domain.creation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.UnknownMazeException;

/**
 * Loads each {@link MazeSource} once at start-up, returns independent copies from
 * {@link #load(String)}, and provides summaries through {@link #list()} (Prototype).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class MazeCatalogue {
    private final Map<String, Maze> templates;

    /**
     * Loads and indexes the supplied maze sources.
     *
     * @param sources maze sources to load, in catalogue display order
     * @throws NullPointerException if the list, a source, its id, or its loaded maze is null
     * @throws IllegalArgumentException if two sources declare the same id
     */
    public MazeCatalogue(List<MazeSource> sources) {
        Objects.requireNonNull(sources, "maze sources must not be null");

        Map<String, Maze> loadedTemplates = new LinkedHashMap<>();
        for (MazeSource source : sources) {
            Objects.requireNonNull(source, "maze source must not be null");
            String id = Objects.requireNonNull(source.id(), "maze source id must not be null");
            if (loadedTemplates.containsKey(id)) {
                throw new IllegalArgumentException("Duplicate maze id: " + id);
            }
            Maze maze = Objects.requireNonNull(source.load(), "maze source returned null: " + id);
            loadedTemplates.put(id, maze);
        }
        templates = Collections.unmodifiableMap(loadedTemplates);
    }

    /**
     * Loads an independent copy of the maze with the given id.
     *
     * @param mazeId id of a registered maze
     * @return an independent copy of the registered maze
     * @throws UnknownMazeException if no maze has the supplied id
     */
    public Maze load(String mazeId) {
        Maze template = templates.get(mazeId);
        if (template == null) {
            throw new UnknownMazeException("Unknown maze: " + mazeId);
        }
        return template.copy();
    }

    /**
     * Lists the id, display name, width, and height of each registered maze.
     *
     * @return an immutable list of maze summaries in source order
     */
    public List<MazeInfo> list() {
        List<MazeInfo> mazeInfos = new ArrayList<>(templates.size());
        for (Map.Entry<String, Maze> entry : templates.entrySet()) {
            Maze maze = entry.getValue();
            String name = maze instanceof MazeBuilder.NamedMaze namedMaze
                    ? namedMaze.name()
                    : entry.getKey();
            mazeInfos.add(new MazeInfo(entry.getKey(), name, maze.width(), maze.height()));
        }
        return List.copyOf(mazeInfos);
    }
}
