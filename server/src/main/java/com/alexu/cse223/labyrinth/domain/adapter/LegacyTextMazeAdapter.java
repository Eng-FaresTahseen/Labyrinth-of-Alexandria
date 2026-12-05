package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.MazeSource;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Adapter: wraps LegacyTextMazeReader so the legacy .txt format speaks MazeSource (D12).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class LegacyTextMazeAdapter implements MazeSource {

    @Override
    public String id() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Maze load() {
        throw new UnsupportedOperationException("TODO");
    }
}
