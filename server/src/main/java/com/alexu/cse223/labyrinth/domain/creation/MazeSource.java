package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Target interface of the Adapter: anything that can load a Maze.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public interface MazeSource {

    /**
     * Returns the stable id used to register and retrieve the source's maze.
     *
     * @return the maze id
     */
    String id();

    /**
     * Loads and validates the maze represented by this source.
     *
     * @return the loaded maze
     * @throws com.alexu.cse223.labyrinth.domain.model.InvalidMazeException if the resource is
     *         unreadable or the maze breaks a maze rule
     */
    Maze load();
}
