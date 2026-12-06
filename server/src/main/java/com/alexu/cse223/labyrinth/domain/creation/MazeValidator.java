package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.strategy.BfsPathFinder;

/**
 * Rejects a maze unless: 8<=W,H<=40, one ENTRANCE, >=1 EXIT, paired loopholes, every EXIT reachable (D10).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class MazeValidator {
    private final BfsPathFinder pathFinder = new BfsPathFinder();

    public void validate(Maze maze) throws InvalidMazeException {
        if (maze == null) {
            throw new InvalidMazeException("Maze must not be null");
        }
        if (maze.width() < 8 || maze.width() > 40 || maze.height() < 8 || maze.height() > 40) {
            throw new InvalidMazeException("Maze width and height must each be between 8 and 40");
        }

        Position entrance = null;
        int entranceCount = 0;
        int exitCount = 0;
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                Position position = new Position(x, y);
                CellType type = maze.cellAt(position);
                if (type == CellType.ENTRANCE) {
                    entrance = position;
                    entranceCount++;
                } else if (type == CellType.EXIT) {
                    exitCount++;
                }

                Position partner = maze.loopholePartner(position);
                if (type == CellType.LOOPHOLE) {
                    if (partner == null
                            || !maze.isInside(partner)
                            || maze.cellAt(partner) != CellType.LOOPHOLE
                            || !position.equals(maze.loopholePartner(partner))) {
                        throw new InvalidMazeException("Every LOOPHOLE must have exactly one LOOPHOLE partner");
                    }
                } else if (partner != null) {
                    throw new InvalidMazeException("Only LOOPHOLE cells can be linked as partners");
                }
            }
        }

        if (entranceCount != 1) {
            throw new InvalidMazeException("Maze must have exactly one ENTRANCE");
        }
        if (exitCount == 0) {
            throw new InvalidMazeException("Maze must have at least one EXIT");
        }

        for (Position exit : maze.exits()) {
            if (pathFinder.shortestPath(maze, entrance, exit).isEmpty()) {
                throw new InvalidMazeException("Every EXIT must be reachable from the ENTRANCE");
            }
        }
    }

}
