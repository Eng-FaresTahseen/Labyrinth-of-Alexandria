package com.alexu.cse223.labyrinth.domain.creation;

import java.util.List;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;

/**
 * Loads every MazeSource once at start-up; load(id) returns a copy (Prototype).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class MazeCatalogue {
    // TODO public API (see the diagram):
    //   MazeCatalogue(List<MazeSource>)
    //   Maze load(String mazeId)  -> UnknownMazeException
    //   List<MazeInfo> list()

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public MazeCatalogue(List<MazeSource> sources) {
        throw new UnsupportedOperationException("TODO");
    }

    public Maze load(String mazeId) {
        throw new UnsupportedOperationException("TODO");
    }

    public List<MazeInfo> list() {
        throw new UnsupportedOperationException("TODO");
    }

}
