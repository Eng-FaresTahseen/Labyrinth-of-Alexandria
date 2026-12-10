package com.alexu.cse223.labyrinth.domain.creation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Enforces maze dimensions, a single entrance, at least one exit, paired loopholes, and
 * reachability of every exit from the entrance (D10).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class MazeValidator {

    /** Creates the MazeValidator with its default settings; it keeps no state outside its own fields. */
    public MazeValidator() {
    }

    /**
     * Validates the structure and playability of a maze.
     *
     * @param maze maze to validate
     * @throws InvalidMazeException if the maze is null or violates a validation rule
     */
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

                Position partner = null;
                try {
                    partner = maze.loopholePartner(position);
                } catch (IllegalArgumentException ignored) {
                    partner = null;
                }
                if (type == CellType.LOOPHOLE) {
                    if (partner == null
                            || !maze.isInside(partner)
                            || maze.cellAt(partner) != CellType.LOOPHOLE
                            || !position.equals(loopholePartnerOrNull(maze, partner))) {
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
            if (shortestPath(maze, entrance, exit).isEmpty()) {
                throw new InvalidMazeException("Every EXIT must be reachable from the ENTRANCE");
            }
        }
    }

    private static Position loopholePartnerOrNull(Maze maze, Position position) {
        try {
            return maze.loopholePartner(position);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static List<Position> shortestPath(Maze maze, Position from, Position to) {
        if (from == null || !maze.isInside(from) || !maze.isInside(to)) {
            return List.of();
        }
        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Position> previous = new HashMap<>();
        queue.add(from);
        previous.put(from, null);

        while (!queue.isEmpty()) {
            Position current = queue.remove();
            if (current.equals(to)) {
                List<Position> path = new ArrayList<>();
                for (Position step = to; step != null; step = previous.get(step)) {
                    path.add(step);
                }
                Collections.reverse(path);
                return path;
            }
            for (Direction direction : Direction.values()) {
                Position next = current.step(direction);
                if (maze.isWalkable(next) && !previous.containsKey(next)) {
                    previous.put(next, current);
                    queue.add(next);
                }
            }
        }
        return List.of();
    }

}
