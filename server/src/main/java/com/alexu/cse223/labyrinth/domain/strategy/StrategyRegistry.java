package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.UnknownLevelException;

/**
 * Maps levelId to its strategy. Built from a {@code List<EnemyMovementStrategy>} (Spring injects
 * every {@code @Component}), so adding a level means adding one class and editing nothing else.
 *
 * <p>Owner: Role 3 (Strategies) · UML: diagram 06</p>
 */
public class StrategyRegistry {

    /** Levels listed first, in this order; any other level follows, sorted by id. */
    private static final List<String> PREFERRED_ORDER = List.of("easy", "medium", "hard");

    private final Map<String, EnemyMovementStrategy> strategies;

    /**
     * Registers every strategy under {@code levelDescriptor().id()}.
     *
     * @param strategies the strategies to register; must not be null or empty
     * @throws NullPointerException     if {@code strategies} or one of its elements is null
     * @throws IllegalArgumentException if {@code strategies} is empty
     * @throws IllegalStateException    if two strategies declare the same level id
     */
    public StrategyRegistry(List<EnemyMovementStrategy> strategies) {
        Objects.requireNonNull(strategies, "strategies");
        if (strategies.isEmpty()) {
            throw new IllegalArgumentException("At least one enemy movement strategy is required");
        }
        List<EnemyMovementStrategy> sorted = new ArrayList<>(strategies);
        sorted.forEach(s -> Objects.requireNonNull(s, "strategy"));
        sorted.sort(Comparator
                .comparingInt((EnemyMovementStrategy s) -> orderOf(s.levelDescriptor().id()))
                .thenComparing(s -> s.levelDescriptor().id()));

        Map<String, EnemyMovementStrategy> byId = new LinkedHashMap<>();
        for (EnemyMovementStrategy s : sorted) {
            String id = s.levelDescriptor().id();
            if (byId.put(id, s) != null) {
                throw new IllegalStateException("Duplicate level id: " + id);
            }
        }
        this.strategies = Collections.unmodifiableMap(byId);
    }

    private static int orderOf(String id) {
        int index = PREFERRED_ORDER.indexOf(id);
        return index >= 0 ? index : PREFERRED_ORDER.size();
    }

    /**
     * Looks up the strategy of a level.
     *
     * @param levelId the level id, for example "easy"
     * @return the registered strategy; never null
     * @throws UnknownLevelException if no strategy is registered under {@code levelId}
     *                               (including null); the API maps it to HTTP 400
     */
    public EnemyMovementStrategy forLevel(String levelId) {
        EnemyMovementStrategy strategy = strategies.get(levelId);
        if (strategy == null) {
            throw new UnknownLevelException(levelId);
        }
        return strategy;
    }

    /**
     * Lists the available levels for the client's level picker.
     *
     * @return an unmodifiable list in a stable order: easy, medium, hard, then any other level
     *         sorted by id
     */
    public List<LevelDescriptor> levels() {
        return strategies.values().stream().map(EnemyMovementStrategy::levelDescriptor).toList();
    }
}
