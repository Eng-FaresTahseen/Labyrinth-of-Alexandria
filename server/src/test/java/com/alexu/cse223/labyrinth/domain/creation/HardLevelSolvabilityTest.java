package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.engine.CellEffectResolver;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.strategy.AStarPathFinder;
import com.alexu.cse223.labyrinth.domain.strategy.GreedyChaseStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.RandomWalkStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.ShortestPathChaseStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;

/** Every Hard game on every shipped maze can be won, for any seed (D28). */
class HardLevelSolvabilityTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
    private static final int SEEDS = 60;

    private final MazeCatalogue catalogue = GameRegistry.getInstance().mazeCatalogue();
    private final DefaultInhabitantFactory inhabitants = new DefaultInhabitantFactory();
    private final StrategyRegistry strategies = new StrategyRegistry(List.of(
            new RandomWalkStrategy(), new GreedyChaseStrategy(),
            new ShortestPathChaseStrategy(new AStarPathFinder())));
    private final SolvabilityChecker checker = new SolvabilityChecker();
    private final GameEngine engine = new GameEngine(new EventBus(), new CellEffectResolver(CLOCK),
            new GemSpawner(inhabitants), CLOCK);

    @Test
    void everyShippedMaze_everySeed_hasAWinningRoute_thatWinsInTheRealEngine() {
        for (MazeInfo info : catalogue.list()) {
            for (long seed = 0; seed < SEEDS; seed++) {
                GameSession session = new GameSessionBuilder(catalogue, inhabitants, strategies, CLOCK)
                        .playerName("Tester").forMaze(info.id()).level("hard").seed(seed)
                        .gemRate(0.15, 3).build();
                String where = info.id() + ", seed " + seed;

                assertEquals(4, session.enemies().size(), "Hard keeps its four enemies: " + where);
                List<Direction> route = checker
                        .findWinningRoute(session.maze(), session.enemies(), session.strategy())
                        .orElseThrow(() -> new AssertionError("no winning route: " + where));

                engine.begin(session);
                for (Direction move : route) {
                    engine.playTurn(session, move);
                }
                assertEquals(GameStatus.WON, session.status(), where);
                assertTrue(session.hero().lives() >= Hero.START_LIVES, "no life lost: " + where);
            }
        }
    }

    @Test
    void sameSeed_givesTheSameEnemyPlacement() {
        for (MazeInfo info : catalogue.list()) {
            GameSession a = build(info.id(), 7L);
            GameSession b = build(info.id(), 7L);
            assertEquals(a.enemyPositions(), b.enemyPositions(), info.id());
        }
    }

    private GameSession build(String mazeId, long seed) {
        return new GameSessionBuilder(catalogue, inhabitants, strategies, CLOCK)
                .playerName("Tester").forMaze(mazeId).level("hard").seed(seed).build();
    }
}
