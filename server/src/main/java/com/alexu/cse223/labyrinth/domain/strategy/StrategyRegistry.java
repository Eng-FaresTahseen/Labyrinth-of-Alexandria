package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.List;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;

/**
 * Maps levelId to its strategy. Built from a List<EnemyMovementStrategy> (Spring injects every @Component).
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
public class StrategyRegistry {
    // TODO public API (see the diagram):
    //   StrategyRegistry(List<EnemyMovementStrategy>)
    //   EnemyMovementStrategy forLevel(String levelId)  -> UnknownLevelException
    //   List<LevelDescriptor> levels()

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public StrategyRegistry(List<EnemyMovementStrategy> strategies) {
        throw new UnsupportedOperationException("TODO");
    }

    public EnemyMovementStrategy forLevel(String levelId) {
        throw new UnsupportedOperationException("TODO");
    }

    public List<LevelDescriptor> levels() {
        throw new UnsupportedOperationException("TODO");
    }

}
