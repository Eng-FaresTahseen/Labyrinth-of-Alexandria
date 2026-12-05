package com.alexu.cse223.labyrinth.domain.strategy;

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
}
