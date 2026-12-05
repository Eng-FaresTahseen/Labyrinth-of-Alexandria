package com.alexu.cse223.labyrinth.domain.creation;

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
}
