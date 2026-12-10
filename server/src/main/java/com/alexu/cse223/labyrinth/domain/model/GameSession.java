package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * One running (or finished) game: the maze, the hero, the enemies, the gems and the counters.
 *
 * <p>GameSession is the only mutable aggregate of the model. It holds state and keeps it
 * consistent (counters, the gem list, the status), but it does not apply any game rule: the
 * engine decides what happens and calls the methods below. It never reads the clock; the
 * start and end times are passed in, so tests with a fixed clock get exact scores.
 *
 * <p>Not thread-safe: the facade must not play two turns of the same game at once.
 * 
 * <p>Owner: Role 1 (Model + Events)</p>
 */
public class GameSession {

    private final String id;
    private final String playerName;
    private final SessionConfig config;
    private final Maze maze;
    private final Hero hero;
    private final List<Enemy> enemies;
    private final List<Gem> gems = new ArrayList<>();
    private final EnemyMovementStrategy strategy;
    private final RandomSource random;
    private final Instant startedAt;

    private Instant endedAt;
    private int turn;
    private int gemsCollected;
    private GameStatus status = GameStatus.IN_PROGRESS;

    /**
     * Creates a session in the IN_PROGRESS state at turn 0 with no gems on the board.
     * The enemy list is copied, but the Maze, Hero and Enemy objects are used as given, so the
     * caller must not share them with another game.
     *
     * @param id         the game id; must not be null
     * @param playerName the player's name; must not be null
     * @param config     the settings the game was built with; must not be null
     * @param maze       this game's own copy of the maze; must not be null
     * @param hero       the hero, normally standing on the entrance; must not be null
     * @param enemies    the enemies in the order the engine will move them; must not be null
     * @param strategy   the level's movement strategy; must not be null
     * @param random     this game's random source; must not be null
     * @param startedAt  the moment the game was built, from the injected Clock; must not be null
     * @throws NullPointerException if any argument is null
     */
    public GameSession(String id, String playerName, SessionConfig config, Maze maze, Hero hero,
                       List<Enemy> enemies, EnemyMovementStrategy strategy, RandomSource random,
                       Instant startedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.playerName = Objects.requireNonNull(playerName, "playerName");
        this.config = Objects.requireNonNull(config, "config");
        this.maze = Objects.requireNonNull(maze, "maze");
        this.hero = Objects.requireNonNull(hero, "hero");
        this.enemies = new ArrayList<>(Objects.requireNonNull(enemies, "enemies"));
        this.strategy = Objects.requireNonNull(strategy, "strategy");
        this.random = Objects.requireNonNull(random, "random");
        this.startedAt = Objects.requireNonNull(startedAt, "startedAt");
    }

    /**
     * Returns the game id.
     *
     * @return the game id
     */
    public String id() {
        return id;
    }

    /**
     * Returns the player's name.
     *
     * @return the player's name
     */
    public String playerName() {
        return playerName;
    }

    /**
     * Returns the settings fixed at creation, including the resolved seed.
     *
     * @return the settings fixed at creation, including the resolved seed
     */
    public SessionConfig config() {
        return config;
    }

    /**
     * Returns this game's own maze copy.
     *
     * @return this game's own maze copy
     */
    public Maze maze() {
        return maze;
    }

    /**
     * Returns the live hero object; only the engine should change it.
     *
     * @return the live hero object; only the engine should change it
     */
    public Hero hero() {
        return hero;
    }

    /**
     * Returns the enemies in the order the engine moves them. That order is fixed for the whole
     * game, which keeps a seeded game replayable.
     *
     * @return an unmodifiable view of the live enemy objects
     */
    public List<Enemy> enemies() {
        return Collections.unmodifiableList(enemies);
    }

    /**
     * Returns an unmodifiable view of the gems currently on the board, oldest first.
     *
     * @return an unmodifiable view of the gems currently on the board, oldest first
     */
    public List<Gem> gems() {
        return Collections.unmodifiableList(gems);
    }

    /**
     * Returns the movement strategy chosen when the game was created.
     *
     * @return the movement strategy chosen when the game was created
     */
    public EnemyMovementStrategy strategy() {
        return strategy;
    }

    /**
     * Returns this game's random source; the only allowed source of randomness.
     *
     * @return this game's random source; the only allowed source of randomness
     */
    public RandomSource random() {
        return random;
    }

    /**
     * Returns IN_PROGRESS, WON or LOST.
     *
     * @return IN_PROGRESS, WON or LOST
     */
    public GameStatus status() {
        return status;
    }

    /**
     * Returns the number of turns played; rejected moves do not count.
     *
     * @return the number of turns played; rejected moves do not count
     */
    public int turn() {
        return turn;
    }

    /**
     * Returns the number of gems the hero has picked up.
     *
     * @return the number of gems the hero has picked up
     */
    public int gemsCollected() {
        return gemsCollected;
    }

    /**
     * Returns the moment the game was built.
     *
     * @return the moment the game was built
     */
    public Instant startedAt() {
        return startedAt;
    }

    /**
     * Returns the moment the game ended, or empty while it is IN_PROGRESS.
     *
     * @return the moment the game ended, or empty while it is IN_PROGRESS
     */
    public Optional<Instant> endedAt() {
        return Optional.ofNullable(endedAt);
    }

    /**
     * Returns true once the status is WON or LOST; such a game accepts no more moves.
     *
     * @return true once the status is WON or LOST; such a game accepts no more moves
     */
    public boolean isFinished() {
        return status != GameStatus.IN_PROGRESS;
    }

    /** Counts one more turn. The engine calls it only for a legal move, never for a rejected one. */
    public void nextTurn() {
        turn++;
    }

    /**
     * Finds the enemy standing on a cell.
     *
     * @param p the cell to look at; must not be null
     * @return the first enemy in list order standing on {@code p}, or empty if there is none
     */
    public Optional<Enemy> enemyAt(Position p) {
        for (Enemy e : enemies) {
            if (e.position().equals(p)) {
                return Optional.of(e);
            }
        }
        return Optional.empty();
    }

    /**
     * Finds the gem lying on a cell.
     *
     * @param p the cell to look at; must not be null
     * @return the gem on {@code p}, or empty if there is none
     */
    public Optional<Gem> gemAt(Position p) {
        for (Gem g : gems) {
            if (g.position().equals(p)) {
                return Optional.of(g);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns the cells all enemies stand on right now.
     *
     * @return a new set, iterated in enemy list order; changing it does not affect the game
     */
    public Set<Position> enemyPositions() {
        Set<Position> result = new LinkedHashSet<>();
        for (Enemy e : enemies) {
            result.add(e.position());
        }
        return result;
    }

    /**
     * Sends every enemy back to its spawn cell. The engine calls this after each life the hero
     * loses, so that she does not respawn on the ENTRANCE straight into the enemies that just
     * caught her (D27). Does nothing to the hero, the gems or the turn counter.
     */
    public void returnEnemiesHome() {
        for (Enemy e : enemies) {
            e.returnHome();
        }
    }

    /**
     * Puts a gem on the board. It does not check the gem limit or whether the cell is free:
     * {@code GemSpawner} decides that before calling.
     *
     * @param gem the gem to add; must not be null
     * @throws NullPointerException if {@code gem} is null
     */
    public void addGem(Gem gem) {
        gems.add(Objects.requireNonNull(gem, "gem"));
    }

    /**
     * Removes a gem from the board and counts it as collected. The engine calls only this
     * method when the hero picks a gem up; it does not change the hero's lives.
     *
     * @param gem the gem to collect; must be one currently on the board
     * @throws IllegalArgumentException if the gem is not on the board (for example it was
     *                                  already collected), in which case nothing changes
     */
    public void collectGem(Gem gem) {
        if (!gems.remove(gem)) {
            throw new IllegalArgumentException("Gem is not on the board: " + gem.position());
        }
        gemsCollected++;
    }

    /**
     * Ends the game with the given result and records the end time.
     *
     * @param result WON or LOST
     * @param now    the end time, from the injected Clock; must not be null
     * @throws IllegalArgumentException if {@code result} is IN_PROGRESS
     * @throws IllegalStateException    if the game has already finished
     * @throws NullPointerException     if an argument is null
     */
    public void finish(GameStatus result, Instant now) {
        Objects.requireNonNull(result, "result");
        Objects.requireNonNull(now, "now");
        if (result == GameStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("A game cannot finish as IN_PROGRESS");
        }
        if (isFinished()) {
            throw new IllegalStateException("Game " + id + " has already finished");
        }
        this.status = result;
        this.endedAt = now;
    }

    /**
     * Computes the final score from the counters and {@code Duration.between(startedAt, endedAt)}.
     *
     * @return the score, or empty while the game is IN_PROGRESS
     */
    public Optional<Score> score() {
        if (!isFinished()) {
            return Optional.empty();
        }
        return Optional.of(new Score(gemsCollected, turn, hero.lives(),
                Duration.between(startedAt, endedAt)));
    }

    /**
     * Takes an immutable picture of the game as it is now. Later changes to the session do not
     * affect it. The grid has one String per row using {@code # . S E O L}.
     *
     * @return a snapshot whose score is null while the game is IN_PROGRESS
     */
    public GameSnapshot snapshot() {
        List<String> grid = new ArrayList<>();
        for (int y = 0; y < maze.height(); y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < maze.width(); x++) {
                row.append(symbolOf(maze.cellAt(new Position(x, y))));
            }
            grid.add(row.toString());
        }
        List<Position> enemyCells = new ArrayList<>();
        for (Enemy e : enemies) {
            enemyCells.add(e.position());
        }
        List<Position> gemCells = new ArrayList<>();
        for (Gem g : gems) {
            gemCells.add(g.position());
        }
        return new GameSnapshot(id, playerName, config.levelId(), status, turn,
                maze.width(), maze.height(), grid, hero.position(), hero.lives(),
                enemyCells, gemCells, gemsCollected, score().orElse(null));
    }

    private static char symbolOf(CellType type) {
        return switch (type) {
            case WALL -> '#';
            case FLOOR -> '.';
            case ENTRANCE -> 'S';
            case EXIT -> 'E';
            case WELL -> 'O';
            case LOOPHOLE -> 'L';
        };
    }
}