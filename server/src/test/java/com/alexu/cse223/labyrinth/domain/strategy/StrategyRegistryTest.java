package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.UnknownLevelException;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/** Tests of {@link StrategyRegistry}. Owner: Role 3 (Strategies) · UML: diagram 06 */
class StrategyRegistryTest {

    private final RandomWalkStrategy easy = new RandomWalkStrategy();
    private final GreedyChaseStrategy medium = new GreedyChaseStrategy(3);
    private final ShortestPathChaseStrategy hard = new ShortestPathChaseStrategy(new AStarPathFinder());

    /** What a 4th level costs: one new class. Nothing existing is edited. */
    private static class FrozenStrategy implements EnemyMovementStrategy {
        @Override
        public LevelDescriptor levelDescriptor() {
            return new LevelDescriptor("frozen", "Frozen", 2);
        }

        @Override
        public Position nextPosition(Position from, MovementContext ctx) {
            return from;
        }
    }

    @Test
    void forLevel_returnsStrategy() {
        var registry = new StrategyRegistry(List.of(easy, medium, hard));
        assertSame(easy, registry.forLevel("easy"));
        assertSame(medium, registry.forLevel("medium"));
        assertSame(hard, registry.forLevel("hard"));
    }

    @Test
    void unknownLevel_throws() {
        var registry = new StrategyRegistry(List.of(easy, medium, hard));
        UnknownLevelException e = assertThrows(UnknownLevelException.class, () -> registry.forLevel("nightmare"));
        assertTrue(e.getMessage().contains("nightmare"));
        assertThrows(UnknownLevelException.class, () -> registry.forLevel(null));
    }

    @Test
    void builtWithoutSpring() {
        var registry = new StrategyRegistry(List.of(
                new RandomWalkStrategy(), new GreedyChaseStrategy(3),
                new ShortestPathChaseStrategy(new AStarPathFinder())));
        assertEquals(3, registry.levels().size());
    }

    @Test
    void levels_areInStableOrder_whateverTheInputOrder() {
        var registry = new StrategyRegistry(List.of(hard, easy, medium));
        assertEquals(List.of("easy", "medium", "hard"),
                registry.levels().stream().map(LevelDescriptor::id).toList());
    }

    @Test
    void levels_carryNameAndEnemyCount() {
        var registry = new StrategyRegistry(List.of(easy, medium, hard));
        assertEquals(List.of(new LevelDescriptor("easy", "Easy", 2),
                new LevelDescriptor("medium", "Medium", 3),
                new LevelDescriptor("hard", "Hard", 4)), registry.levels());
    }

    @Test
    void levels_listCannotBeModified() {
        var registry = new StrategyRegistry(List.of(easy));
        List<LevelDescriptor> levels = registry.levels();
        assertThrows(UnsupportedOperationException.class, () -> levels.add(new LevelDescriptor("x", "X", 2)));
    }

    @Test
    void duplicateLevelId_failsAtConstruction() {
        assertThrows(IllegalStateException.class,
                () -> new StrategyRegistry(List.of(easy, new RandomWalkStrategy())));
    }

    @Test
    void emptyOrNullList_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new StrategyRegistry(List.of()));
        assertThrows(NullPointerException.class, () -> new StrategyRegistry(null));
        List<EnemyMovementStrategy> withNull = new ArrayList<>();
        withNull.add(easy);
        withNull.add(null);
        assertThrows(NullPointerException.class, () -> new StrategyRegistry(withNull));
    }

    @Test
    void fourthLevel_needsOnlyANewClass() {
        var registry = new StrategyRegistry(List.of(new FrozenStrategy(), hard, easy, medium));
        assertEquals(List.of("easy", "medium", "hard", "frozen"),
                registry.levels().stream().map(LevelDescriptor::id).toList());
        EnemyMovementStrategy frozen = registry.forLevel("frozen");
        Position here = new Position(3, 3);
        assertEquals(here, frozen.nextPosition(here,
                new MovementContext(TestMazes.openRoom8x8(), new Position(5, 5), Set.of(),
                        new com.alexu.cse223.labyrinth.testsupport.FixedRandomSource(0.5))));
    }
}
