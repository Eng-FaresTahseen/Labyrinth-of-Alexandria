package com.alexu.cse223.labyrinth.domain.model;

/**
 * All mutable state of one game: maze, hero, enemies, gems, strategy, status, time stamps.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public class GameSession {
    // TODO public API (see the diagram):
    //   String id(), String playerName(), SessionConfig config(), EnemyMovementStrategy strategy()
    //   Maze maze(), Hero hero(), List<Enemy> enemies(), List<Gem> gems(), RandomSource random()
    //   int turn(), GameStatus status(), boolean isFinished(), void nextTurn()
    //   Optional<Enemy> enemyAt(Position), Optional<Gem> gemAt(Position), Set<Position> enemyPositions()
    //   addGem(Gem), collectGem(Gem)  (removes it, gemsCollected++)
    //   finish(GameStatus, Instant now), Optional<Score> score(), GameSnapshot snapshot()

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    public String id() {
        throw new UnsupportedOperationException("TODO");
    }

    public GameSnapshot snapshot() {
        throw new UnsupportedOperationException("TODO");
    }

}
