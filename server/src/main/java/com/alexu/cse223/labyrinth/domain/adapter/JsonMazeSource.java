package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.MazeSource;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Loads a maze from mazes/*.json (format: docs/team/maze-format.md).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class JsonMazeSource implements MazeSource {

    @Override
    public String id() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Maze load() {
        throw new UnsupportedOperationException("TODO");
    }
}
