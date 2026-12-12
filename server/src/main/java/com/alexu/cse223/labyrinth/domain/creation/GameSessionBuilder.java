package com.alexu.cse223.labyrinth.domain.creation;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.SessionConfig;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;

/**
 * Builder of GameSession. NOT a Spring bean: a new one per request (D19).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class GameSessionBuilder {
    private static final double DEFAULT_GEM_PROBABILITY = 0.15;
    private static final int DEFAULT_MAX_GEMS = 3;
    private static final int MIN_ENEMIES = 2;
    private static final int MAX_PLACEMENT_ATTEMPTS = 400;
    /** Candidates checked at the same time; fixed, so results do not depend on the machine. */
    private static final int PLACEMENT_BATCH = 8;
    /** State budget for one placement check; a placement that needs more is rejected and another is drawn. */
    private static final int PLACEMENT_MAX_STATES = 5_000;

    private final MazeCatalogue catalogue;
    private final InhabitantFactory inhabitants;
    private final StrategyRegistry strategies;
    private final Clock clock;

    private final SolvabilityChecker solvability = new SolvabilityChecker();

    private String playerName;
    private String mazeId;
    private String levelId;
    private Long seed;
    private double gemProbability = DEFAULT_GEM_PROBABILITY;
    private int maxGems = DEFAULT_MAX_GEMS;

    /**
     * Creates a per-request builder with its required creation dependencies.
     *
     * @param catalogue supplies independent maze instances
     * @param inhabitants creates the session's enemies
     * @param strategies resolves the requested level
     * @param clock supplies seed fallback and session start time
     * @throws NullPointerException if any dependency is null
     */
    public GameSessionBuilder(
            MazeCatalogue catalogue,
            InhabitantFactory inhabitants,
            StrategyRegistry strategies,
            Clock clock) {
        this.catalogue = Objects.requireNonNull(catalogue, "maze catalogue must not be null");
        this.inhabitants = Objects.requireNonNull(inhabitants, "inhabitant factory must not be null");
        this.strategies = Objects.requireNonNull(strategies, "strategy registry must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Sets the player's display name.
     *
     * @param playerName non-blank player name
     * @return this builder
     * @throws NullPointerException if {@code playerName} is null
     * @throws IllegalArgumentException if {@code playerName} is blank
     */
    public GameSessionBuilder playerName(String playerName) {
        this.playerName = requireText(playerName, "player name");
        return this;
    }

    /**
     * Selects the maze for the game.
     *
     * @param mazeId non-blank id of a maze in the catalogue
     * @return this builder
     * @throws NullPointerException if {@code mazeId} is null
     * @throws IllegalArgumentException if {@code mazeId} is blank
     */
    public GameSessionBuilder forMaze(String mazeId) {
        this.mazeId = requireText(mazeId, "maze id");
        return this;
    }

    /**
     * Selects the enemy strategy level for the game.
     *
     * @param levelId non-blank level id
     * @return this builder
     * @throws NullPointerException if {@code levelId} is null
     * @throws IllegalArgumentException if {@code levelId} is blank
     */
    public GameSessionBuilder level(String levelId) {
        this.levelId = requireText(levelId, "level id");
        return this;
    }

    /**
     * Sets the seed used to initialize the session's random source.
     *
     * @param seed deterministic seed for this game
     * @return this builder
     */
    public GameSessionBuilder seed(long seed) {
        this.seed = seed;
        return this;
    }

    /**
     * Sets the gem spawn probability and maximum number of gems.
     *
     * @param probability spawn probability in the inclusive range [0, 1]
     * @param maxGems maximum number of gems present at once
     * @return this builder
     * @throws IllegalArgumentException if probability is not finite or outside [0, 1],
     *         or if {@code maxGems} is negative
     */
    public GameSessionBuilder gemRate(double probability, int maxGems) {
        if (!Double.isFinite(probability) || probability < 0 || probability > 1) {
            throw new IllegalArgumentException("Gem probability must be between 0 and 1");
        }
        if (maxGems < 0) {
            throw new IllegalArgumentException("Maximum gems must not be negative");
        }
        this.gemProbability = probability;
        this.maxGems = maxGems;
        return this;
    }

    /**
     * Builds a new game session from the configured player, maze, and level.
     * If no seed was supplied, the clock's current millisecond value is used.
     *
     * @return the newly initialized session
     * @throws IllegalStateException if player name, maze id, or level id was not configured
     * @throws com.alexu.cse223.labyrinth.domain.model.UnknownLevelException if the level is unknown
     * @throws com.alexu.cse223.labyrinth.domain.model.UnknownMazeException if the maze is unknown
     */
    public GameSession build() {
        String configuredPlayerName = requireConfigured(playerName, "player name");
        String configuredMazeId = requireConfigured(mazeId, "maze id");
        String configuredLevelId = requireConfigured(levelId, "level id");

        EnemyMovementStrategy strategy = strategies.forLevel(configuredLevelId);
        Maze maze = catalogue.load(configuredMazeId);
        long resolvedSeed = seed == null ? clock.millis() : seed;
        SessionConfig config = new SessionConfig(
                configuredMazeId, configuredLevelId, resolvedSeed, gemProbability, maxGems);

        return createSession(
                UUID.randomUUID().toString(), configuredPlayerName, config, maze, strategy);
    }

    /**
     * Builds a fresh session replaying the previous session's identity and configuration.
     *
     * @param previous session to restart
     * @return a fresh session with the same id, player name, and configuration
     * @throws NullPointerException if {@code previous} or its configuration is null
     */
    public GameSession restartOf(GameSession previous) {
        Objects.requireNonNull(previous, "previous game session must not be null");
        SessionConfig config = Objects.requireNonNull(previous.config(), "previous session config must not be null");

        EnemyMovementStrategy strategy = strategies.forLevel(config.levelId());
        Maze maze = catalogue.load(config.mazeId());

        return createSession(previous.id(), previous.playerName(), config, maze, strategy);
    }

    private GameSession createSession(
            String id,
            String playerName,
            SessionConfig config,
            Maze maze,
            EnemyMovementStrategy strategy) {
        RandomSource random = new SeededRandomSource(config.seed());
        LevelDescriptor level = strategy.levelDescriptor();
        List<Enemy> enemies = placeEnemies(maze, level, strategy, random);
        return new GameSession(
                id,
                playerName,
                config,
                maze,
                new Hero(maze.entrance()),
                enemies,
                strategy,
                random,
                clock.instant());
    }

    /**
     * Places the enemies. For a deterministic strategy (the Hard level) the placement is drawn again until
     * the hero has a safe way to an EXIT (D28), so that every Hard game can be won. The draws come from the
     * game's own seeded random source, so a seed still gives the same game every time. If no placement of the
     * full enemy count works, the count is lowered, down to the minimum of two. If nothing works at all (a maze
     * with no reachable EXIT, say) the very first placement is kept unchanged.
     */
    private List<Enemy> placeEnemies(Maze maze, LevelDescriptor level, EnemyMovementStrategy strategy,
                                     RandomSource random) {
        List<Enemy> first = inhabitants.createEnemies(maze, level, random);
        if (!strategy.isDeterministic()) {
            return first;
        }
        if (solvability.hasWinningRoute(maze, first, strategy, PLACEMENT_MAX_STATES)) {
            return first;
        }
        // Candidates are drawn in a fixed order and checked in parallel, a fixed-size batch at a time. The first
        // winner in draw order is kept, so a seed gives the same game however many cores there are.
        List<List<Enemy>> batch = new ArrayList<>(PLACEMENT_BATCH);
        for (int count = level.enemyCount(); count >= MIN_ENEMIES; count--) {
            LevelDescriptor reduced = new LevelDescriptor(level.id(), level.displayName(), count);
            for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {
                batch.add(inhabitants.createEnemies(maze, reduced, random));
                boolean lastOfCount = attempt == MAX_PLACEMENT_ATTEMPTS - 1;
                if (batch.size() == PLACEMENT_BATCH || lastOfCount) {
                    List<Enemy> winner = firstSolvable(maze, batch, strategy);
                    if (winner != null) {
                        return winner;
                    }
                    batch.clear();
                }
            }
        }
        return first;
    }

    /** Checks the candidates on all cores and returns the earliest solvable one, or null. */
    private List<Enemy> firstSolvable(Maze maze, List<List<Enemy>> candidates, EnemyMovementStrategy strategy) {
        boolean[] ok = new boolean[candidates.size()];
        IntStream.range(0, ok.length).parallel().forEach(i ->
                ok[i] = solvability.hasWinningRoute(maze, candidates.get(i), strategy, PLACEMENT_MAX_STATES));
        for (int i = 0; i < ok.length; i++) {
            if (ok[i]) {
                return candidates.get(i);
            }
        }
        return null;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    private static String requireConfigured(String value, String name) {
        if (value == null) {
            throw new IllegalStateException(name + " must be configured before building a game");
        }
        return value;
    }
}
