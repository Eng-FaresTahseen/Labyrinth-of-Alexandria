package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Target interface of the Adapter: anything that can load a Maze.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public interface MazeSource {

    String id();

    /** @throws com.alexu.cse223.labyrinth.domain.model.InvalidMazeException if the file breaks a maze rule */
    Maze load();
}
