package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SessionConfig;
import com.alexu.cse223.labyrinth.domain.model.UnknownLevelException;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;

class GameSessionBuilderTest {
    private static final Instant NOW = Instant.parse("2026-01-02T03:04:05Z");
    private static final String PLAYER = "Explorer";
    private static final String MAZE_ID = "test-maze";
    private static final String LEVEL_ID = "easy";
    private static final LevelDescriptor LEVEL = new LevelDescriptor(LEVEL_ID, "Easy", 2);

    private final MazeCatalogue catalogue = mock(MazeCatalogue.class);
    private final InhabitantFactory inhabitants = mock(InhabitantFactory.class);
    private final StrategyRegistry strategies = mock(StrategyRegistry.class);
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
    private final Maze maze = mock(Maze.class);
    private final EnemyMovementStrategy strategy = mock(EnemyMovementStrategy.class);

    @Test
    void buildResolvesAndStoresSeedAndGemSettings() {
        configureDependencies();

        GameSession session = builder()
                .seed(42L)
                .gemRate(0.25, 2)
                .build();

        assertEquals(PLAYER, session.playerName());
        assertEquals(new SessionConfig(MAZE_ID, LEVEL_ID, 42L, 0.25, 2), session.config());
        verify(inhabitants).createEnemies(eq(maze), eq(LEVEL), any(RandomSource.class));
    }

    @Test
    void buildUsesClockForAnOmittedSeed() {
        configureDependencies();

        GameSession session = builder().build();

        assertEquals(NOW.toEpochMilli(), session.config().seed());
        assertEquals(0.15, session.config().gemProbability(), 0.000001);
        assertEquals(3, session.config().maxGems());
    }

    @Test
    void unknownLevelFailsBeforeLoadingMaze() {
        when(strategies.forLevel(LEVEL_ID)).thenThrow(new UnknownLevelException("Unknown level"));

        assertThrows(UnknownLevelException.class, () -> builder().build());

        verifyNoInteractions(catalogue);
    }

    @Test
    void restartKeepsTheOriginalIdPlayerAndConfiguration() {
        configureDependencies();
        GameSession original = builder().seed(42L).gemRate(0.25, 2).build();

        GameSession restarted = builder().restartOf(original);

        assertEquals(original.id(), restarted.id());
        assertEquals(original.playerName(), restarted.playerName());
        assertEquals(original.config(), restarted.config());
    }

    @Test
    void gemRateRejectsInvalidSettings() {
        assertThrows(IllegalArgumentException.class, () -> builder().gemRate(-0.1, 3));
        assertThrows(IllegalArgumentException.class, () -> builder().gemRate(0.5, -1));
    }

    private GameSessionBuilder builder() {
        return new GameSessionBuilder(catalogue, inhabitants, strategies, clock)
                .playerName(PLAYER)
                .forMaze(MAZE_ID)
                .level(LEVEL_ID);
    }

    private void configureDependencies() {
        when(strategies.forLevel(LEVEL_ID)).thenReturn(strategy);
        when(strategy.levelDescriptor()).thenReturn(LEVEL);
        when(catalogue.load(MAZE_ID)).thenReturn(maze);
        when(maze.entrance()).thenReturn(new Position(1, 1));
        when(inhabitants.createEnemies(eq(maze), eq(LEVEL), any(RandomSource.class))).thenReturn(List.of());
    }
}
