package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.*;
import com.alexu.cse223.labyrinth.domain.creation.*;
import com.alexu.cse223.labyrinth.domain.engine.*;
import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.repository.*;
import com.alexu.cse223.labyrinth.domain.strategy.*;
import com.alexu.cse223.labyrinth.testsupport.*;
import org.junit.jupiter.api.*;

import java.time.*;
import java.util.*;
import java.util.function.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Plays whole games through the facade with the real classes and no Spring: the real
 * {@link GameRegistry}, {@link StrategyRegistry}, {@link DefaultInhabitantFactory},
 * {@link GameEngine}, {@link EventBus} with a {@link HudProjector}, and a {@code Clock.fixed}.
 * The wiring in {@link #wire} copies {@code AppConfig}. This is also the demo scenario of the video.
 *
 * <p>Two kinds of fixture are used:
 * <ul>
 *   <li><b>Small fixed mazes</b> from {@link TestMazes}, with no enemies, so each test controls
 *       exactly what the hero meets. {@code DefaultInhabitantFactory} demands at least two enemies
 *       outside the entrance radius, which the small mazes cannot hold, so a factory that creates
 *       no enemies stands in for it (gems still come from the real factory).</li>
 *   <li><b>The shipped mazes and the three real strategies</b> for the determinism and HUD tests.</li>
 * </ul>
 *
 * <p>Owner: Role C (Start Screen + Routing + Integration Test) · UML: diagram 10</p>
 */
class GameFlowIntegrationTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-10T10:00:00Z"), ZoneOffset.UTC);
    private static final String PLAYER = "Player";
    private static final String STILL = "still";

    private static final Direction DOWN = Direction.DOWN;
    private static final Direction LEFT = Direction.LEFT;
    private static final Direction RIGHT = Direction.RIGHT;

    /** Every game started by a test; removed afterwards because the GameRegistry is a singleton. */
    private final List<String> startedGames = new ArrayList<>();

    @AfterEach
    void forgetGames() {
        for (String id : startedGames) {
            GameRegistry.getInstance().remove(id);
        }
        startedGames.clear();
    }

    // ------------------------------------------------------------------ winningGame

    @Test
    void winningGame() {
        GameFacade facade = smallMazeFacade(0.0, 0);
        String id = start(facade, "open-room", 1L).gameId();

        // (1,1) -> (6,1) -> (6,6): five RIGHT, then five DOWN, onto the EXIT.
        List<Direction> path = new ArrayList<>();
        repeat(path, RIGHT, 5);
        repeat(path, DOWN, 5);
        List<TurnResult> turns = play(facade, id, path);

        for (int i = 0; i < turns.size() - 1; i++) {
            assertThat(types(turns.get(i))).containsExactly("HeroMoved", "TurnCompleted");
            assertThat(turns.get(i).snapshot().status()).isEqualTo(GameStatus.IN_PROGRESS);
            assertThat(turns.get(i).snapshot().score()).isNull();
        }

        TurnResult last = turns.get(turns.size() - 1);
        assertThat(types(last)).containsExactly("HeroMoved", "GameEnded"); // the last turn has no TurnCompleted
        assertThat(last.snapshot().status()).isEqualTo(GameStatus.WON);
        assertThat(last.snapshot().hero()).isEqualTo(new Position(6, 6));

        Score score = last.snapshot().score();
        assertThat(score).isNotNull();
        assertThat(score.gemsCollected()).isEqualTo(0);
        assertThat(score.turnsTaken()).isEqualTo(10);
        assertThat(score.livesRemaining()).isEqualTo(Hero.START_LIVES);
        assertThat(score.elapsed()).isEqualTo(Duration.ZERO);

        GameEnded ended = only(last, GameEnded.class);
        assertThat(ended.status()).isEqualTo(GameStatus.WON);
        assertThat(ended.score()).isEqualTo(score);

        assertThat(facade.getGame(id).status()).isEqualTo(GameStatus.WON);
        assertThatThrownBy(() -> facade.move(id, RIGHT)).isInstanceOf(GameFinishedException.class);
        assertThat(facade.getGame(id).turn()).isEqualTo(10); // the refused move changed nothing
    }

    // ------------------------------------------------------------------ losingGame

    @Test
    void losingGame() {
        GameFacade facade = smallMazeFacade(0.0, 0);
        String id = start(facade, "corridor-well", 1L).gameId();
        Position entrance = new Position(1, 1);

        // The WELL at (4,1) is the third cell to the right. Falling in costs a life and the hero
        // restarts at the entrance, so three falls (9 moves) cost all three lives.
        for (int fall = 1; fall <= Hero.START_LIVES; fall++) {
            TurnResult first = facade.move(id, RIGHT);
            TurnResult second = facade.move(id, RIGHT);
            assertThat(types(first)).containsExactly("HeroMoved", "TurnCompleted");
            assertThat(types(second)).containsExactly("HeroMoved", "TurnCompleted");

            TurnResult third = facade.move(id, RIGHT);
            LifeLost lost = only(third, LifeLost.class);
            assertThat(lost.cause()).isEqualTo(LossCause.WELL);
            assertThat(lost.livesLeft()).isEqualTo(Hero.START_LIVES - fall);
            assertThat(lost.respawnAt()).isEqualTo(entrance);
            assertThat(third.snapshot().hero()).isEqualTo(entrance);
            assertThat(third.snapshot().lives()).isEqualTo(Hero.START_LIVES - fall);

            if (fall < Hero.START_LIVES) {
                assertThat(types(third)).containsExactly("HeroMoved", "LifeLost", "TurnCompleted");
                assertThat(third.snapshot().status()).isEqualTo(GameStatus.IN_PROGRESS);
            } else {
                assertThat(types(third)).containsExactly("HeroMoved", "LifeLost", "GameEnded");
                assertThat(third.snapshot().status()).isEqualTo(GameStatus.LOST);
                assertThat(only(third, GameEnded.class).status()).isEqualTo(GameStatus.LOST);
            }
        }

        GameSnapshot finalState = facade.getGame(id);
        assertThat(finalState.status()).isEqualTo(GameStatus.LOST);
        assertThat(finalState.lives()).isEqualTo(0);
        assertThat(finalState.score()).isNotNull();
        assertThat(finalState.score().livesRemaining()).isEqualTo(0);
        assertThat(finalState.score().turnsTaken()).isEqualTo(9);
        assertThat(facade.getHud(id).lives()).isEqualTo(0);
        assertThatThrownBy(() -> facade.move(id, RIGHT)).isInstanceOf(GameFinishedException.class);
    }

    // ------------------------------------------------------------------ loopholeTeleports

    @Test
    void loopholeTeleports() {
        GameFacade facade = smallMazeFacade(0.0, 0);
        String id = start(facade, "loophole-pair", 1L).gameId();

        facade.move(id, RIGHT); // (2,1), plain floor
        TurnResult enter = facade.move(id, RIGHT); // onto the loophole at (3,1)

        assertThat(types(enter)).containsExactly("HeroMoved", "TeleportedThroughLoophole", "TurnCompleted");
        HeroMoved moved = only(enter, HeroMoved.class);
        assertThat(moved.to()).isEqualTo(new Position(3, 1));
        TeleportedThroughLoophole teleport = only(enter, TeleportedThroughLoophole.class);
        assertThat(teleport.from()).isEqualTo(new Position(3, 1));
        assertThat(teleport.to()).isEqualTo(new Position(5, 1));

        // D4: the hero ends on the partner cell and is not sent back.
        assertThat(enter.snapshot().hero()).isEqualTo(new Position(5, 1));
        assertThat(facade.getGame(id).hero()).isEqualTo(new Position(5, 1));
        assertThat(facade.getHud(id).position()).isEqualTo(new Position(5, 1));
        assertThat(enter.snapshot().status()).isEqualTo(GameStatus.IN_PROGRESS);

        // The EXIT is right next to the partner cell: one more move wins, with no second teleport.
        TurnResult win = facade.move(id, RIGHT);
        assertThat(types(win)).containsExactly("HeroMoved", "GameEnded");
        assertThat(win.snapshot().status()).isEqualTo(GameStatus.WON);
        assertThat(win.snapshot().hero()).isEqualTo(new Position(6, 1));
    }

    // ------------------------------------------------------------------ gemCollected

    @Test
    void gemCollected() {
        // p = 1 and G = 1: a gem appears at the end of the first turn, on a floor cell of the corridor.
        GameFacade facade = smallMazeFacade(1.0, 1);
        String id = start(facade, "gem-corridor", 1L).gameId();

        TurnResult first = facade.move(id, RIGHT);
        assertThat(types(first)).containsExactly("HeroMoved", "GemSpawned", "TurnCompleted");
        assertThat(first.snapshot().gems()).hasSize(1);
        assertThat(only(first, GemSpawned.class).at()).isEqualTo(first.snapshot().gems().get(0));
        assertThat(first.snapshot().lives()).isEqualTo(Hero.START_LIVES);
        assertThat(first.snapshot().gemsCollected()).isEqualTo(0);

        TurnResult pickup = walkOntoGem(facade, id);

        GemCollected collected = only(pickup, GemCollected.class);
        assertThat(collected.lives()).isEqualTo(Hero.START_LIVES + 1);
        assertThat(collected.gemsCollected()).isEqualTo(1);
        assertThat(pickup.snapshot().lives()).isEqualTo(Hero.START_LIVES + 1);
        assertThat(pickup.snapshot().gemsCollected()).isEqualTo(1);

        HudSnapshot hud = facade.getHud(id);
        assertThat(hud.lives()).isEqualTo(Hero.START_LIVES + 1);
        assertThat(hud.gemsCollected()).isEqualTo(1);
    }

    @Test
    void livesNeverGoAboveFive() {
        GameFacade facade = smallMazeFacade(1.0, 1);
        String id = start(facade, "gem-corridor", 1L).gameId();
        facade.move(id, RIGHT); // spawns the first gem

        int[] expectedLives = {4, 5, Hero.MAX_LIVES, Hero.MAX_LIVES}; // 3 + 1, 4 + 1, then capped
        for (int collected = 1; collected <= expectedLives.length; collected++) {
            TurnResult pickup = walkOntoGem(facade, id);
            assertThat(pickup.snapshot().lives()).isEqualTo(expectedLives[collected - 1]);
            assertThat(pickup.snapshot().gemsCollected()).isEqualTo(collected); // the gem still counts
            assertThat(facade.getHud(id).lives()).isEqualTo(expectedLives[collected - 1]);
        }
    }

    // ------------------------------------------------------------------ sameSeedSameGame

    @Test
    void sameSeedSameGame() {
        GameFacade facade = realFacade();
        List<String> mazes = mazeIds(facade);
        List<String> levels = levelIds(facade);
        assertThat(mazes).isNotEmpty();
        assertThat(levels).isNotEmpty();
        List<Direction> script = randomScript(7L, 150);

        for (String maze : mazes) {
            for (String level : levels) {
                List<String> run1 = transcript(facade, maze, level, 42L, script);
                List<String> run2 = transcript(facade, maze, level, 42L, script);
                assertThat(run2).as(maze + " / " + level).isEqualTo(run1);
            }
        }
    }

    // ------------------------------------------------------------------ hudMatchesSnapshot

    @Test
    void hudMatchesSnapshot() {
        GameFacade facade = realFacade();

        for (String maze : mazeIds(facade)) {
            for (String level : levelIds(facade)) {
                for (long seed = 1; seed <= 3; seed++) {
                    GameSnapshot begin = start(facade, maze, level, seed);
                    String id = begin.gameId();
                    String where = maze + " / " + level + " / seed " + seed;
                    assertHudMatches(facade.getHud(id), begin, where + " at start");

                    int checkedMoves = 0; // successful moves of this one game
                    for (Direction direction : randomScript(seed, 200)) {
                        GameSnapshot before = facade.getGame(id);
                        HudSnapshot hudBefore = facade.getHud(id);
                        Optional<TurnResult> turn = tryMove(facade, id, direction);
                        if (turn.isEmpty()) {
                            // a wall: the server answers 400 and nothing changes, neither the game nor the HUD
                            assertThat(facade.getGame(id)).as(where + " game after wall " + direction).isEqualTo(before);
                            assertThat(facade.getHud(id)).as(where + " HUD after wall " + direction).isEqualTo(hudBefore);
                            continue;
                        }
                        GameSnapshot snapshot = turn.get().snapshot();
                        assertHudMatches(facade.getHud(id), snapshot, where + " turn " + snapshot.turn());
                        checkedMoves++;
                        if (snapshot.status() != GameStatus.IN_PROGRESS) {
                            break;
                        }
                    }
                    assertThat(checkedMoves).as(where + ": successful moves checked").isGreaterThanOrEqualTo(1);
                }
            }
        }
    }

    // ------------------------------------------------------------------ restartAndDelete

    @Test
    void restartAndDelete() {
        GameFacade facade = smallMazeFacade(0.0, 0);
        String id = start(facade, "corridor-well", 5L).gameId();
        String other = start(facade, "open-room", 6L).gameId();

        // Three RIGHT moves fall into the well; the fourth is a normal step from the entrance.
        play(facade, id, List.of(RIGHT, RIGHT, RIGHT, RIGHT));
        GameSnapshot played = facade.getGame(id);
        assertThat(played.turn()).isEqualTo(4);
        assertThat(played.lives()).isEqualTo(Hero.START_LIVES - 1);
        assertThat(played.hero()).isEqualTo(new Position(2, 1));
        assertThat(facade.getHud(id).turn()).isEqualTo(4);

        // Restart: same id, everything back to the start, including the HUD.
        GameSnapshot restarted = facade.restart(id);
        assertThat(restarted.gameId()).isEqualTo(id);
        assertThat(restarted.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(restarted.turn()).isEqualTo(0);
        assertThat(restarted.lives()).isEqualTo(Hero.START_LIVES);
        assertThat(restarted.hero()).isEqualTo(new Position(1, 1));
        assertThat(restarted.gemsCollected()).isEqualTo(0);
        assertThat(facade.getGame(id)).isEqualTo(restarted);

        HudSnapshot hud = facade.getHud(id);
        assertThat(hud.lives()).isEqualTo(Hero.START_LIVES);
        assertThat(hud.position()).isEqualTo(new Position(1, 1));
        assertThat(hud.turn()).isEqualTo(0);
        assertThat(hud.gemsCollected()).isEqualTo(0);
        assertThat(hud.levelId()).isEqualTo(STILL);

        // The restarted game is playable.
        assertThat(facade.move(id, RIGHT).snapshot().turn()).isEqualTo(1);

        // Delete: the game and its HUD are gone, and the other game is not touched.
        facade.deleteGame(id);
        assertThatThrownBy(() -> facade.getGame(id)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.getHud(id)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.move(id, RIGHT)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.restart(id)).isInstanceOf(GameNotFoundException.class);
        assertThatThrownBy(() -> facade.deleteGame(id)).isInstanceOf(GameNotFoundException.class);
        assertThat(facade.getGame(other).turn()).isEqualTo(0);
        assertThat(facade.getHud(other).turn()).isEqualTo(0);
    }

    @Test
    void restartAfterGameOverStartsAFreshGame() {
        GameFacade facade = smallMazeFacade(0.0, 0);
        String id = start(facade, "exit-next-to-entrance", 1L).gameId();

        assertThat(facade.move(id, RIGHT).snapshot().status()).isEqualTo(GameStatus.WON);
        assertThatThrownBy(() -> facade.move(id, RIGHT)).isInstanceOf(GameFinishedException.class);

        GameSnapshot restarted = facade.restart(id);
        assertThat(restarted.gameId()).isEqualTo(id);
        assertThat(restarted.status()).isEqualTo(GameStatus.IN_PROGRESS);
        assertThat(restarted.score()).isNull();

        TurnResult again = facade.move(id, RIGHT);
        assertThat(again.snapshot().status()).isEqualTo(GameStatus.WON);
        assertThat(again.snapshot().score().turnsTaken()).isEqualTo(1);
    }

    // ------------------------------------------------------------------ wiring (copies AppConfig)

    private static GameFacade wire(MazeCatalogue catalogue, InhabitantFactory inhabitants,
                                   List<EnemyMovementStrategy> strategies,
                                   double gemProbability, int maxGems) {
        HudProjector hud = new HudProjector();
        EventBus bus = new EventBus();
        bus.register(hud);
        bus.register(new EventLog());
        GameEngine engine = new GameEngine(bus, new CellEffectResolver(FIXED_CLOCK),
                new GemSpawner(inhabitants), FIXED_CLOCK);
        return new GameFacade(GameRegistry.getInstance(), catalogue, inhabitants,
                new StrategyRegistry(strategies), engine, hud, FIXED_CLOCK, gemProbability, maxGems);
    }

    /** The shipped mazes, the three real strategies, the real factory and the production gem rate. */
    private static GameFacade realFacade() {
        return wire(GameRegistry.getInstance().mazeCatalogue(), new DefaultInhabitantFactory(),
                List.of(new RandomWalkStrategy(), new GreedyChaseStrategy(),
                        new ShortestPathChaseStrategy(new AStarPathFinder())),
                0.15, 3);
    }

    /** Small fixed mazes, no enemies; the gem rate is chosen by the test. */
    private static GameFacade smallMazeFacade(double gemProbability, int maxGems) {
        MazeCatalogue catalogue = new MazeCatalogue(List.of(
                source("corridor-well", TestMazes::corridorWithWell),
                source("loophole-pair", TestMazes::withLoopholePair),
                source("open-room", TestMazes::openRoom8x8),
                source("exit-next-to-entrance", TestMazes::exitNextToEntrance),
                source("gem-corridor", () -> TestMazes.fromRows("gem-corridor",
                        "########",
                        "#S....E#",
                        "########"))));
        return wire(catalogue, new NoEnemiesFactory(), List.of(new StillStrategy()), gemProbability, maxGems);
    }

    private static MazeSource source(String id, Supplier<Maze> maze) {
        return new MazeSource() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public Maze load() {
                return maze.get();
            }
        };
    }

    /** Real gems, no enemies: the small test mazes cannot hold the two enemies a real level needs. */
    private static final class NoEnemiesFactory implements InhabitantFactory {
        private final InhabitantFactory real = new DefaultInhabitantFactory();

        @Override
        public List<Enemy> createEnemies(Maze maze, LevelDescriptor level, RandomSource random) {
            return List.of();
        }

        @Override
        public Gem createGem(Position position) {
            return real.createGem(position);
        }
    }

    /** A level with zero enemies whose strategy never moves anybody. */
    private static final class StillStrategy implements EnemyMovementStrategy {
        @Override
        public LevelDescriptor levelDescriptor() {
            return new LevelDescriptor(STILL, "Still", 0);
        }

        @Override
        public Position nextPosition(Position from, MovementContext ctx) {
            return from;
        }
    }

    // ------------------------------------------------------------------ helpers

    private GameSnapshot start(GameFacade facade, String mazeId, long seed) {
        return start(facade, mazeId, STILL, seed);
    }

    private GameSnapshot start(GameFacade facade, String mazeId, String levelId, long seed) {
        GameSnapshot snapshot = facade.startGame(new StartGameCommand(PLAYER, mazeId, levelId, seed));
        startedGames.add(snapshot.gameId());
        return snapshot;
    }

    private static List<TurnResult> play(GameFacade facade, String id, List<Direction> moves) {
        List<TurnResult> turns = new ArrayList<>();
        for (Direction direction : moves) {
            turns.add(facade.move(id, direction));
        }
        return turns;
    }

    private static Optional<TurnResult> tryMove(GameFacade facade, String id, Direction direction) {
        try {
            return Optional.of(facade.move(id, direction));
        } catch (IllegalMoveException wall) {
            return Optional.empty();
        }
    }

    private static void repeat(List<Direction> path, Direction direction, int times) {
        for (int i = 0; i < times; i++) {
            path.add(direction);
        }
    }

    /** Corridor only: walks toward the single gem along the row until a move collects it. */
    private static TurnResult walkOntoGem(GameFacade facade, String id) {
        for (int step = 0; step < 20; step++) {
            GameSnapshot now = facade.getGame(id);
            assertThat(now.gems()).as("a gem is on the board at step " + step).isNotEmpty();
            Position gem = now.gems().get(0);
            Direction direction = gem.x() > now.hero().x() ? RIGHT : LEFT;
            TurnResult result = facade.move(id, direction);
            if (result.events().stream().anyMatch(event -> event instanceof GemCollected)) {
                return result;
            }
        }
        throw new AssertionError("The hero never reached the gem");
    }

    private static List<Direction> randomScript(long seed, int length) {
        Random random = new Random(seed);
        List<Direction> script = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            script.add(Direction.values()[random.nextInt(Direction.values().length)]);
        }
        return script;
    }

    private static List<String> mazeIds(GameFacade facade) {
        return facade.listMazes().stream().map(MazeInfo::id).toList();
    }

    private static List<String> levelIds(GameFacade facade) {
        return facade.listLevels().stream().map(LevelDescriptor::id).toList();
    }

    private static List<String> types(TurnResult turn) {
        return turn.events().stream().map(event -> event.getClass().getSimpleName()).toList();
    }

    /** The one event of the given type in a turn; fails if there is none or more than one. */
    private static <T extends GameEvent> T only(TurnResult turn, Class<T> type) {
        List<T> found = turn.events().stream().filter(type::isInstance).map(type::cast).toList();
        assertThat(found).hasSize(1);
        return found.get(0);
    }

    private static void assertHudMatches(HudSnapshot hud, GameSnapshot snapshot, String where) {
        assertThat(hud.lives()).as(where + ": lives").isEqualTo(snapshot.lives());
        assertThat(hud.position()).as(where + ": position").isEqualTo(snapshot.hero());
        assertThat(hud.turn()).as(where + ": turn").isEqualTo(snapshot.turn());
        assertThat(hud.gemsCollected()).as(where + ": gems").isEqualTo(snapshot.gemsCollected());
        assertThat(hud.levelId()).as(where + ": level").isEqualTo(snapshot.levelId());
        assertThat(hud.bearingDegrees()).as(where + ": bearing").isGreaterThanOrEqualTo(0.0);
        assertThat(hud.bearingDegrees()).as(where + ": bearing").isLessThan(360.0);
    }

    /**
     * Plays a game and writes down everything observable: the snapshot, the events and the HUD of
     * every turn. Events are plain classes without equals, so they are described field by field.
     * The random game id is replaced, since two games never share an id.
     */
    private List<String> transcript(GameFacade facade, String mazeId, String levelId, long seed,
                                    List<Direction> script) {
        GameSnapshot begin = start(facade, mazeId, levelId, seed);
        String id = begin.gameId();
        List<String> log = new ArrayList<>();
        log.add(withoutId(begin.toString(), id));
        for (Direction direction : script) {
            try {
                TurnResult turn = facade.move(id, direction);
                StringBuilder line = new StringBuilder(withoutId(turn.snapshot().toString(), id));
                for (GameEvent event : turn.events()) {
                    line.append(" | ").append(describe(event));
                }
                log.add(line.toString());
                log.add("hud " + facade.getHud(id));
            } catch (IllegalMoveException wall) {
                log.add("wall " + direction);
            } catch (GameFinishedException over) {
                log.add("over " + direction);
            }
        }
        return log;
    }

    private static String withoutId(String text, String id) {
        return text.replace(id, "<id>");
    }

    private static String describe(GameEvent event) {
        String head = event.getClass().getSimpleName() + "@" + event.turn();
        if (event instanceof HeroMoved moved) {
            return head + " " + moved.from() + "->" + moved.to();
        }
        if (event instanceof TeleportedThroughLoophole teleported) {
            return head + " " + teleported.from() + "->" + teleported.to();
        }
        if (event instanceof LifeLost lost) {
            return head + " " + lost.cause() + " lives=" + lost.livesLeft() + " respawn=" + lost.respawnAt();
        }
        if (event instanceof GemCollected collected) {
            return head + " lives=" + collected.lives() + " gems=" + collected.gemsCollected();
        }
        if (event instanceof GemSpawned spawned) {
            return head + " " + spawned.at();
        }
        if (event instanceof GameEnded ended) {
            return head + " " + ended.status() + " " + ended.score();
        }
        return head; // TurnCompleted carries nothing else
    }
}