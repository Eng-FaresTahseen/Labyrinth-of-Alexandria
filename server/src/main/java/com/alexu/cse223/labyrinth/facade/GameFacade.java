package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.HudProjector;
import com.alexu.cse223.labyrinth.domain.adapter.HudSnapshot;
import com.alexu.cse223.labyrinth.domain.creation.GameSessionBuilder;
import com.alexu.cse223.labyrinth.domain.creation.InhabitantFactory;
import com.alexu.cse223.labyrinth.domain.creation.MazeCatalogue;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.TurnResult;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.strategy.StrategyRegistry;

import java.time.Clock;
import java.util.List;
import java.util.function.Supplier;

/**
 * Facade: the single entry point into the domain for the controllers. Every use case is one
 * method here, so the controllers never see the builder, the registry or the engine.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 10</p>
 */
public class GameFacade {

    private final GameRepository games;
    private final MazeCatalogue catalogue;
    private final StrategyRegistry strategies;
    private final GameEngine engine;
    private final HudProjector hud;
    private final Supplier<GameSessionBuilder> builders;
    private final double gemProbability;
    private final int maxGems;

    /**
     * Production constructor (called by {@code AppConfig}).
     *
     * @param games          the game repository ({@code GameRegistry.getInstance()})
     * @param catalogue      maze templates
     * @param inhabitants    creates enemies and gems
     * @param strategies     level id -> enemy strategy
     * @param engine         the stateless turn engine
     * @param hud            HUD observer, read by {@link #getHud(String)}
     * @param clock          time source, passed to every new builder
     * @param gemProbability p: chance of a gem spawning per turn
     * @param maxGems        G: maximum number of gems on the board
     */
    public GameFacade(GameRepository games, MazeCatalogue catalogue, InhabitantFactory inhabitants,
                      StrategyRegistry strategies, GameEngine engine, HudProjector hud, Clock clock,
                      double gemProbability, int maxGems) {
        this(games, catalogue, strategies, engine, hud,
                () -> new GameSessionBuilder(catalogue, inhabitants, strategies, clock), // D19: new per request
                gemProbability, maxGems);
    }

    /**
     * Test constructor: lets a test hand in a mocked builder.
     *
     * @param builders called once per request; must return a NEW builder every time
     */
    GameFacade(GameRepository games, MazeCatalogue catalogue, StrategyRegistry strategies, GameEngine engine,
               HudProjector hud, Supplier<GameSessionBuilder> builders, double gemProbability, int maxGems) {
        this.games = games;
        this.catalogue = catalogue;
        this.strategies = strategies;
        this.engine = engine;
        this.hud = hud;
        this.builders = builders;
        this.gemProbability = gemProbability;
        this.maxGems = maxGems;
    }

    /**
     * Returns every maze the player can choose.
     *
     * @return every maze the player can choose
     */
    public List<MazeInfo> listMazes() {
        return catalogue.list();
    }

    /**
     * Returns every level the player can choose.
     *
     * @return every level the player can choose
     */
    public List<LevelDescriptor> listLevels() {
        return strategies.levels();
    }

    /**
     * Builds a new game, stores it, then starts it ({@code GameStarted} is published).
     * The session is saved only after {@code build()} succeeds, so a failed start leaves nothing behind.
     *
     * @param command player name, maze, level and optional seed
     * @return the snapshot of the new game
     * @throws com.alexu.cse223.labyrinth.domain.model.UnknownLevelException if the level id is unknown (400)
     * @throws com.alexu.cse223.labyrinth.domain.model.UnknownMazeException  if the maze id is unknown (404)
     */
    public GameSnapshot startGame(StartGameCommand command) {
        GameSessionBuilder builder = builders.get()
                .playerName(command.playerName())
                .forMaze(command.mazeId())
                .level(command.levelId())
                .gemRate(gemProbability, maxGems);
        if (command.seed() != null) {
            builder = builder.seed(command.seed()); // no seed -> the builder takes one from the Clock (D21)
        }
        GameSession session = builder.build();
        games.save(session);
        return engine.begin(session);
    }

    /**
     * Looks up a game and returns its current state without changing it.
     *
     * @param id game id
     * @return the current snapshot of the game
     * @throws GameNotFoundException if there is no such game (404)
     */
    public GameSnapshot getGame(String id) {
        return find(id).snapshot();
    }

    /**
     * Plays one turn.
     *
     * @param id        game id
     * @param direction the hero's move
     * @return the new snapshot and every event of the turn, in order
     * @throws GameNotFoundException if there is no such game (404)
     * @throws com.alexu.cse223.labyrinth.domain.model.IllegalMoveException  if the move hits a wall or leaves the grid (400)
     * @throws com.alexu.cse223.labyrinth.domain.model.GameFinishedException if the game is already over (409)
     */
    public TurnResult move(String id, Direction direction) {
        return engine.playTurn(find(id), direction);
    }

    /**
     * Returns the HUD that the event observer has built for this game, so reading it never touches the engine.
     *
     * @param id game id
     * @return the HUD (lives, position, turn, compass, gems, level)
     * @throws GameNotFoundException if there is no such game (404)
     */
    public HudSnapshot getHud(String id) {
        find(id);
        return hud.snapshot(id);
    }

    /**
     * Restarts a game with the same id, player, maze, level and seed (D22).
     *
     * @param id game id
     * @return the snapshot of the restarted game
     * @throws GameNotFoundException if there is no such game (404)
     */
    public GameSnapshot restart(String id) {
        GameSession fresh = builders.get().restartOf(find(id));
        games.save(fresh); // same id -> overwrites the old session
        return engine.begin(fresh);
    }

    /**
     * Deletes a game; the engine then publishes {@code GameDeleted} so observers drop their state.
     *
     * @param id game id
     * @throws GameNotFoundException if there is no such game (404)
     */
    public void deleteGame(String id) {
        find(id);
        games.remove(id);
        engine.discard(id);
    }

    private GameSession find(String id) {
        return games.find(id).orElseThrow(() -> new GameNotFoundException("No game with id " + id));
    }
}
