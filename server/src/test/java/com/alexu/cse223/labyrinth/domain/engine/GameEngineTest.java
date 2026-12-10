package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.creation.InhabitantFactory;
import com.alexu.cse223.labyrinth.domain.events.EventBus;
import com.alexu.cse223.labyrinth.domain.events.GameDeleted;
import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.GameStarted;
import com.alexu.cse223.labyrinth.domain.events.GemCollected;
import com.alexu.cse223.labyrinth.domain.events.GemSpawned;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.LossCause;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.events.TurnCompleted;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.GameFinishedException;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.Score;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.model.SessionConfig;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests of {@link GameEngine} (and, through it, {@link CellEffectResolver}): the turn order of
 * diagram 12, every cell rule, the terminal outcomes and the event order. No Spring context.
 *
 * <p>Collaborators are real (EventBus, resolver, spawner, session, mazes) except the
 * InhabitantFactory (Mockito) and the enemy strategy (small test strategies), so these tests do
 * not depend on Role 3 or Role 4 being merged.
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 12</p>
 */
class GameEngineTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final Position START = new Position(1, 1);

    /** Enemies stand still. */
    private static final EnemyMovementStrategy STAY = strategy((from, ctx) -> from);

    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    private List<GameEvent> published;
    private GameEngine engine;
    private CountingRandomSource random;

    @BeforeEach
    void setUp() {
        EventBus bus = new EventBus();
        published = new ArrayList<>();
        bus.register(published::add);
        InhabitantFactory factory = mock(InhabitantFactory.class);
        when(factory.createGem(any(Position.class))).thenAnswer(call -> new Gem(call.getArgument(0)));
        engine = new GameEngine(bus, new CellEffectResolver(clock), new GemSpawner(factory), clock);
        random = new CountingRandomSource(0.99); // roll 0.99 is never below a small p: no gem spawns
    }

    // ---------------------------------------------------------------- helpers

    private static EnemyMovementStrategy strategy(BiFunction<Position, MovementContext, Position> rule) {
        return new EnemyMovementStrategy() {
            @Override
            public LevelDescriptor levelDescriptor() {
                return new LevelDescriptor("test", "Test", 1);
            }

            @Override
            public Position nextPosition(Position from, MovementContext ctx) {
                return rule.apply(from, ctx);
            }
        };
    }

        private GameSession session(String id, Maze maze, Position heroAt, List<Enemy> enemies,
                                EnemyMovementStrategy strategy, RandomSource rnd, double p, int g) {

        return session(id, maze, heroAt, enemies, strategy, rnd, p, g, 7L);
    }


    private GameSession session(String id, Maze maze, Position heroAt, List<Enemy> enemies,
                                EnemyMovementStrategy strategy, RandomSource rnd,
                                double p, int g, long seed) {

        Hero hero = new Hero(maze.entrance());

        hero.moveTo(heroAt);

        SessionConfig config = new SessionConfig(
                maze.id(),
                "test",
                seed,
                p,
                g
        );

        return new GameSession(
                id,
                "Mohamed",
                config,
                maze,
                hero,
                enemies,
                strategy,
                rnd,
                clock.instant()
        );
    }

    /** Session with spawning effectively off (p = 0) and the shared counting random source. */
    private GameSession session(Maze maze, Position heroAt, List<Enemy> enemies, EnemyMovementStrategy strategy) {
        return session("g1", maze, heroAt, enemies, strategy);
    }

    /** Same, with a chosen game id (used to run two games on one engine). */
    private GameSession session(String id, Maze maze, Position heroAt, List<Enemy> enemies,
                                EnemyMovementStrategy strategy) {
        return session(id, maze, heroAt, enemies, strategy, random, 0.0, 3);
    }

    private static List<Class<?>> types(List<GameEvent> events) {
        List<Class<?>> result = new ArrayList<>();
        for (GameEvent event : events) {
            result.add(event.getClass());
        }
        return result;
    }

    private static <T extends GameEvent> T event(List<GameEvent> events, int index, Class<T> type) {
        return type.cast(events.get(index));
    }

    private long count(Class<? extends GameEvent> type) {
        return published.stream().filter(type::isInstance).count();
    }

    // ---------------------------------------------------------------- step 1-2: validation

    @Test
    void legalMove_consumesTurn() {
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(6, 1))), STAY);

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(1, session.turn());
        assertEquals(new Position(2, 1), session.hero().position());
        assertEquals(1, result.snapshot().turn());
        assertEquals(new Position(2, 1), result.snapshot().hero());
        assertEquals(List.of(HeroMoved.class, TurnCompleted.class), types(result.events()));
        HeroMoved moved = event(result.events(), 0, HeroMoved.class);
        assertEquals(START, moved.from());
        assertEquals(new Position(2, 1), moved.to());
        assertEquals(1, moved.turn());
    }

    @Test
    void moveIntoWall_rejected_turnNotConsumed() {
        Enemy enemy = new Enemy(0, new Position(5, 5));
        // This strategy would visibly move the enemy if the engine ran the enemy phase.
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(enemy),
                strategy((from, ctx) -> new Position(from.x(), from.y() + 1)));

        assertThrows(IllegalMoveException.class, () -> engine.playTurn(session, Direction.UP)); // (1,0) is a wall

        assertEquals(0, session.turn());
        assertEquals(START, session.hero().position());
        assertEquals(Hero.START_LIVES, session.hero().lives());
        assertEquals(new Position(5, 5), enemy.position());
        assertTrue(session.gems().isEmpty());
        assertEquals(GameStatus.IN_PROGRESS, session.status());
        assertTrue(published.isEmpty(), "an illegal move publishes no event");
        assertEquals(0, random.totalCalls(), "an illegal move draws no random number");
    }

    @Test
    void moveOffGrid_rejected() {
        // A 3x1 strip: from (0,0) every direction except RIGHT leaves the grid.
        Maze strip = TestMazes.fromRows("strip", "S.E");
        GameSession session = session(strip, new Position(0, 0), List.of(), STAY);

        for (Direction direction : List.of(Direction.UP, Direction.DOWN, Direction.LEFT)) {
            assertThrows(IllegalMoveException.class, () -> engine.playTurn(session, direction));
        }

        assertEquals(0, session.turn());
        assertEquals(new Position(0, 0), session.hero().position());
        assertTrue(published.isEmpty());
    }

    // ---------------------------------------------------------------- step 3: cell effects

    @Test
    void enemyContact_heroWalksIn_losesLife_backToEntrance() {
        Enemy enemy = new Enemy(0, new Position(2, 1));
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(enemy), STAY);

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(2, session.hero().lives());
        assertEquals(START, session.hero().position());
        assertEquals(List.of(HeroMoved.class, LifeLost.class, TurnCompleted.class), types(result.events()));
        LifeLost lost = event(result.events(), 1, LifeLost.class);
        assertEquals(LossCause.ENEMY, lost.cause());
        assertEquals(2, lost.livesLeft());
        assertEquals(START, lost.respawnAt());
    }

    @Test
    void enemyContact_enemyWalksIn_losesLife() {
        Enemy enemy = new Enemy(0, new Position(3, 1));
        // The enemy steps onto the hero's cell.
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(enemy),
                strategy((from, ctx) -> ctx.heroPosition()));

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(new Position(3, 1), enemy.position(), "D27: after the hit the enemy goes back home");
        assertEquals(2, session.hero().lives());
        assertEquals(START, session.hero().position());
        assertEquals(List.of(HeroMoved.class, LifeLost.class, TurnCompleted.class), types(result.events()));
        LifeLost lost = event(result.events(), 1, LifeLost.class);
        assertEquals(LossCause.ENEMY, lost.cause());
        assertEquals(2, lost.livesLeft());
        assertEquals(START, lost.respawnAt());
    }

    @Test
    void well_losesLife_backToEntrance() {
        GameSession session = session(TestMazes.corridorWithWell(), new Position(3, 1), List.of(), STAY);

        TurnResult result = engine.playTurn(session, Direction.RIGHT); // (4,1) is the well

        assertEquals(2, session.hero().lives());
        assertEquals(START, session.hero().position());
        assertEquals(List.of(HeroMoved.class, LifeLost.class, TurnCompleted.class), types(result.events()));
        assertEquals(new Position(4, 1), event(result.events(), 0, HeroMoved.class).to());
        LifeLost lost = event(result.events(), 1, LifeLost.class);
        assertEquals(LossCause.WELL, lost.cause());
        assertEquals(2, lost.livesLeft());
        assertEquals(START, lost.respawnAt());
    }

    @Test
    void loophole_teleports_noLifeLost() {
        GameSession session = session(TestMazes.withLoopholePair(), new Position(2, 1), List.of(), STAY);

        TurnResult result = engine.playTurn(session, Direction.RIGHT); // walks onto (3,1)

        assertEquals(new Position(5, 1), session.hero().position());
        assertEquals(Hero.START_LIVES, session.hero().lives());
        assertEquals(List.of(HeroMoved.class, TeleportedThroughLoophole.class, TurnCompleted.class),
                types(result.events()));
        TeleportedThroughLoophole teleport = event(result.events(), 1, TeleportedThroughLoophole.class);
        assertEquals(new Position(3, 1), teleport.from());
        assertEquals(new Position(5, 1), teleport.to());
        assertEquals(0, count(LifeLost.class));
    }

    @Test
    void loophole_arrivalDoesNotRetrigger() {
        GameSession session = session(TestMazes.withLoopholePair(), new Position(2, 1), List.of(), STAY);

        engine.playTurn(session, Direction.RIGHT);

        // If the partner had fired again, the hero would be thrown back to (3,1) and a second event published.
        assertEquals(new Position(5, 1), session.hero().position());
        assertEquals(1, count(TeleportedThroughLoophole.class));
    }

    @Test
    void loophole_walkingOffAndBackOnto_triggersAgain() {
        GameSession session = session(TestMazes.withLoopholePair(), new Position(2, 1), List.of(), STAY);
        engine.playTurn(session, Direction.RIGHT);   // (3,1) -> teleported to (5,1)

        engine.playTurn(session, Direction.DOWN);    // walks off to (5,2)
        engine.playTurn(session, Direction.UP);      // walks back onto the portal at (5,1): a new entry

        assertEquals(new Position(3, 1), session.hero().position());
        assertEquals(2, count(TeleportedThroughLoophole.class));
    }

    @Test
    void gem_pickUp_plusOneLife() {
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(6, 1))), STAY);
        session.addGem(new Gem(new Position(2, 1)));

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(4, session.hero().lives());
        assertEquals(1, session.gemsCollected());
        assertTrue(session.gems().isEmpty());
        assertEquals(List.of(HeroMoved.class, GemCollected.class, TurnCompleted.class), types(result.events()));
        GemCollected collected = event(result.events(), 1, GemCollected.class);
        assertEquals(4, collected.lives());
        assertEquals(1, collected.gemsCollected());
    }

    @Test
    void gem_cappedAtFive() {
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(6, 1))), STAY);
        session.hero().gainLife();
        session.hero().gainLife(); // 3 -> 5
        session.addGem(new Gem(new Position(2, 1)));

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(Hero.MAX_LIVES, session.hero().lives());
        assertEquals(1, session.gemsCollected(), "the gem is still collected at the cap");
        assertTrue(session.gems().isEmpty());
        assertEquals(Hero.MAX_LIVES, event(result.events(), 1, GemCollected.class).lives());
    }

    @Test
    void enemyAndGemOnTarget_enemyFirst_gemStays() { // D1
        GameSession session = session(TestMazes.openRoom8x8(), START,
                List.of(new Enemy(0, new Position(2, 1))), STAY);
        session.addGem(new Gem(new Position(2, 1)));

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(List.of(HeroMoved.class, LifeLost.class, TurnCompleted.class), types(result.events()));
        assertEquals(2, session.hero().lives());
        assertEquals(START, session.hero().position());
        assertEquals(1, session.gems().size(), "the gem stays where it is");
        assertEquals(0, session.gemsCollected());
        assertEquals(0, count(GemCollected.class));
    }

    @Test
    void lifeLostToEnemy_everyEnemyReturnsHome() { // D27
        Enemy hunter = new Enemy(0, new Position(4, 1));
        Enemy other = new Enemy(1, new Position(6, 6));
        hunter.moveTo(new Position(3, 1)); // wandered away from home before this turn
        other.moveTo(new Position(5, 5));
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(hunter, other),
                strategy((from, ctx) -> from.equals(new Position(3, 1)) ? ctx.heroPosition() : from));

        engine.playTurn(session, Direction.RIGHT); // hero to (2,1); the hunter steps onto her

        assertEquals(2, session.hero().lives());
        assertEquals(START, session.hero().position());
        assertEquals(new Position(4, 1), hunter.position());
        assertEquals(new Position(6, 6), other.position());
    }

    @Test
    void lifeLostInWell_everyEnemyReturnsHome() { // D27
        Enemy enemy = new Enemy(0, new Position(5, 1));
        enemy.moveTo(new Position(2, 1));
        GameSession session = session(TestMazes.corridorWithWell(), new Position(3, 1), List.of(enemy), STAY);

        TurnResult result = engine.playTurn(session, Direction.RIGHT); // (4,1) is the well

        assertEquals(LossCause.WELL, event(result.events(), 1, LifeLost.class).cause());
        assertEquals(new Position(5, 1), enemy.position());
    }

    // ---------------------------------------------------------------- terminal outcomes

    @Test
    void exit_winsGame() {
        Enemy enemy = new Enemy(0, new Position(5, 2));
        GameSession session = session("g1", TestMazes.exitNextToEntrance(), START, List.of(enemy),
                strategy((from, ctx) -> new Position(from.x() + 1, from.y())), new CountingRandomSource(0.0, 0.0), 1.0, 3);

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(GameStatus.WON, session.status());
        assertTrue(session.isFinished());
        assertEquals(List.of(HeroMoved.class, GameEnded.class), types(result.events()));
        GameEnded ended = event(result.events(), 1, GameEnded.class);
        assertEquals(GameStatus.WON, ended.status());
        assertEquals(new Score(0, 1, 3, Duration.ZERO), ended.score());
        assertEquals(GameStatus.WON, result.snapshot().status());
        assertNotNull(result.snapshot().score());
        assertEquals(new Position(5, 2), enemy.position(), "enemies do not move after a win");
        assertTrue(session.gems().isEmpty(), "no gem spawns after a win");
        assertEquals(0, count(TurnCompleted.class));
        assertEquals(published, result.events());
    }

    @Test
    void zeroLives_losesGame() {
        Enemy enemy = new Enemy(0, new Position(5, 1));
        GameSession session = session("g1", TestMazes.corridorWithWell(), new Position(3, 1), List.of(enemy),
                strategy((from, ctx) -> new Position(from.x() - 1, from.y())), new CountingRandomSource(0.0, 0.0), 1.0, 3);
        session.hero().loseLife();
        session.hero().loseLife(); // 1 life left

        TurnResult result = engine.playTurn(session, Direction.RIGHT); // into the well at (4,1)

        assertEquals(GameStatus.LOST, session.status());
        assertEquals(0, session.hero().lives());
        assertEquals(List.of(HeroMoved.class, LifeLost.class, GameEnded.class), types(result.events()));
        LifeLost lost = event(result.events(), 1, LifeLost.class);
        assertEquals(LossCause.WELL, lost.cause());
        assertEquals(0, lost.livesLeft());
        GameEnded ended = event(result.events(), 2, GameEnded.class);
        assertEquals(GameStatus.LOST, ended.status());
        assertEquals(0, ended.score().livesRemaining());
        assertEquals(1, ended.score().turnsTaken());
        assertEquals(new Position(5, 1), enemy.position(), "enemies do not move after the loss");
        assertTrue(session.gems().isEmpty(), "no gem spawns after the loss");
        assertEquals(0, count(TurnCompleted.class));
    }

    @Test
    void zeroLives_afterEnemyMoves_losesGame() {
        CountingRandomSource rnd = new CountingRandomSource(0.0, 0.0);
        GameSession session = session("g1", TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(3, 1))),
                strategy((from, ctx) -> ctx.heroPosition()), rnd, 1.0, 3);
        session.hero().loseLife();
        session.hero().loseLife(); // 1 life left

        TurnResult result = engine.playTurn(session, Direction.RIGHT); // the enemy then walks onto her

        assertEquals(GameStatus.LOST, session.status());
        assertEquals(List.of(HeroMoved.class, LifeLost.class, GameEnded.class), types(result.events()));
        LifeLost lost = event(result.events(), 1, LifeLost.class);
        assertEquals(LossCause.ENEMY, lost.cause());
        assertEquals(0, lost.livesLeft());
        assertEquals(GameStatus.LOST, event(result.events(), 2, GameEnded.class).status());
        assertEquals(0, count(GemSpawned.class));
        assertTrue(session.gems().isEmpty());
        assertEquals(0, rnd.totalCalls(), "no spawn attempt after a terminal loss");
        assertEquals(0, count(TurnCompleted.class));
    }

    @Test
    void moveAfterGameEnds_throwsGameFinished() {
        GameSession session = session(TestMazes.exitNextToEntrance(), START, List.of(), STAY);
        engine.playTurn(session, Direction.RIGHT); // wins
        int eventsBefore = published.size();

        // UP from (2,1) is a wall, yet the finished-game check must come first.
        assertThrows(GameFinishedException.class, () -> engine.playTurn(session, Direction.UP));
        assertThrows(GameFinishedException.class, () -> engine.playTurn(session, Direction.LEFT));

        assertEquals(1, session.turn());
        assertEquals(eventsBefore, published.size());
    }

    // ---------------------------------------------------------------- events

    @Test
    void eventsPublishedInOrder() {
        CountingRandomSource rnd = new CountingRandomSource(0.0, 0.0);
        GameSession session = session("g1", TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(5, 5))),
                STAY, rnd, 1.0, 3);
        session.addGem(new Gem(new Position(2, 1)));

        TurnResult result = engine.playTurn(session, Direction.RIGHT);

        assertEquals(List.of(HeroMoved.class, GemCollected.class, GemSpawned.class, TurnCompleted.class),
                types(result.events()));
        assertEquals(published, result.events(), "bus and TurnResult carry the same events in the same order");
        for (GameEvent event : result.events()) {
            assertEquals("g1", event.gameId());
            assertEquals(1, event.turn());
        }
        // The hero stands on (2,1), so the first free FLOOR cell in row-major order is (3,1).
        assertEquals(new Position(3, 1), event(result.events(), 2, GemSpawned.class).at());
        assertEquals(1, session.gems().size());
        assertEquals(new Position(3, 1), session.gems().get(0).position());
        assertEquals(1, rnd.doubleCalls());
        assertEquals(1, rnd.intCalls());
    }

    @Test
    void begin_publishesGameStarted_andReturnsSnapshot() {
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(5, 5))), STAY);

        GameSnapshot snapshot = engine.begin(session);

        assertEquals(1, published.size());
        GameStarted started = (GameStarted) published.get(0);
        assertEquals("g1", started.gameId());
        assertEquals(0, started.turn());
        assertEquals(Hero.START_LIVES, started.lives());
        assertEquals(START, started.hero());
        assertEquals(List.of(new Position(6, 6)), started.exits());
        assertEquals("test", started.levelId());
        assertEquals("g1", snapshot.gameId());
        assertEquals(GameStatus.IN_PROGRESS, snapshot.status());
        assertEquals(0, session.turn(), "begin changes nothing in the session");
    }

    @Test
    void discard_publishesGameDeleted() {
        engine.discard("g42");

        assertEquals(1, published.size());
        GameDeleted deleted = (GameDeleted) published.get(0);
        assertEquals("g42", deleted.gameId());
        assertEquals(0, deleted.turn());
    }

    // ---------------------------------------------------------------- enemy phase and engine statelessness

    @Test
    void enemiesMoveInListOrder_withOccupiedUpdatedAfterEachMove() {
        List<Position> movedFrom = new ArrayList<>();
        List<Set<Position>> occupiedSeen = new ArrayList<>();
        List<Position> heroSeen = new ArrayList<>();
        List<RandomSource> randomSeen = new ArrayList<>();
        EnemyMovementStrategy recording = strategy((from, ctx) -> {
            movedFrom.add(from);
            occupiedSeen.add(new LinkedHashSet<>(ctx.occupied()));
            heroSeen.add(ctx.heroPosition());
            randomSeen.add(ctx.random());
            return from.equals(new Position(4, 4)) ? new Position(4, 3) : from;
        });
        Enemy first = new Enemy(0, new Position(4, 4));
        Enemy second = new Enemy(1, new Position(5, 5));
        GameSession session = session(TestMazes.openRoom8x8(), START, List.of(first, second), recording);

        engine.playTurn(session, Direction.RIGHT);

        assertEquals(List.of(new Position(4, 4), new Position(5, 5)), movedFrom, "session list order");
        assertEquals(Set.of(new Position(5, 5)), occupiedSeen.get(0), "other enemies only: not the hero, not itself");
        assertEquals(Set.of(new Position(4, 3)), occupiedSeen.get(1), "updated after the first enemy moved");
        assertEquals(List.of(new Position(2, 1), new Position(2, 1)), heroSeen);
        assertSame(session.random(), randomSeen.get(0));
        assertEquals(new Position(4, 3), first.position());
        assertEquals(new Position(5, 5), second.position());
    }

    @Test
    void oneEngineServesTwoIndependentGames() {
        GameSession a = session("A", TestMazes.openRoom8x8(), START, List.of(new Enemy(0, new Position(6, 1))), STAY);
        GameSession b = session("B", TestMazes.corridorWithWell(), START, List.of(), STAY);

        engine.playTurn(a, Direction.RIGHT);
        engine.playTurn(b, Direction.RIGHT);
        engine.playTurn(b, Direction.RIGHT);

        assertEquals(1, a.turn());
        assertEquals(new Position(2, 1), a.hero().position());
        assertEquals(2, b.turn());
        assertEquals(new Position(3, 1), b.hero().position());
        for (GameEvent event : published) {
            assertTrue(event.gameId().equals("A") || event.gameId().equals("B"));
        }
    }

    @Test
    void sameSeed_sameMoves_identicalSnapshots() {
        List<GameSnapshot> first = playSeeded(42L);
        List<GameSnapshot> second = playSeeded(42L);

        assertFalse(first.isEmpty());
        assertEquals(first, second);
    }

    /** Plays up to 30 turns with a wandering enemy that draws from the session's random source. */
    private List<GameSnapshot> playSeeded(long seed) {
        EnemyMovementStrategy wander = strategy((from, ctx) -> {
            Position next = from.step(Direction.values()[ctx.random().nextInt(4)]);
            boolean floor = ctx.maze().isInside(next) && ctx.maze().cellAt(next) == CellType.FLOOR;
            return floor ? next : from;
        });
        GameSession session = session("g1", TestMazes.openRoom8x8(), START,
        List.of(new Enemy(0, new Position(4, 4)),
                new Enemy(1, new Position(5, 2))),
                wander,new SeededRandomSource(seed),0.5,3,seed);
        List<GameSnapshot> snapshots = new ArrayList<>();
        for (int turn = 0; turn < 30 && !session.isFinished(); turn++) {
            Direction direction = session.hero().position().x() == 1 ? Direction.RIGHT : Direction.LEFT;
            snapshots.add(engine.playTurn(session, direction).snapshot());
        }
        return snapshots;
    }
}
