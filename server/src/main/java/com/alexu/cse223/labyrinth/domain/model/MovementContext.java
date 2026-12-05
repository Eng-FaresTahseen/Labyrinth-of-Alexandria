package com.alexu.cse223.labyrinth.domain.model;

import java.util.Set;

/**
 * Read-only input of a strategy. legalNeighbours(): FLOOR only, not occupied by another enemy (D2).
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
public record MovementContext(Maze maze, Position heroPosition, Set<Position> occupied, RandomSource random) {
    // TODO (Role 3): public List<Position> legalNeighbours(Position from)
}
