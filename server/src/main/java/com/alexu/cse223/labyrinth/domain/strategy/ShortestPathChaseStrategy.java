package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Hard level: first step of a BFS shortest path to the hero, recomputed each turn.
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    @Override
    public LevelDescriptor levelDescriptor() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Position nextPosition(Position from, MovementContext ctx) {
        throw new UnsupportedOperationException("TODO");
    }
}
