package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.creation.InhabitantFactory;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.model.GameSession;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MovementContext;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SessionConfig;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests of {@link GemSpawner}: the probability gate, the gem limit G, the free-cell rule and the
 * exact random-draw contract (one nextDouble() per attempt, nextInt() only when a cell is chosen).
 *
 * <p>Owner: Role 2 (Engine) · UML: diagram 04</p>
 */
class GemSpawnerTest {

    private static final Instant START = Instant.parse("2026-01-01T10:00:00Z");

    /** Enemy strategy that is never called by the spawner; present only because a session needs one. */
    private static final EnemyMovementStrategy UNUSED = new EnemyMovementStrategy() {
        @Override
        public LevelDescriptor levelDescriptor() {
            return new LevelDescriptor("test", "Test", 1);
        }

        @Override
        public Position nextPosition(Position from, MovementContext ctx) {
            return from;
        }
    };

    private InhabitantFactory factory;
    private GemSpawner spawner;

    @BeforeEach
    void setUp() {
        factory = mock(InhabitantFactory.class);
        when(factory.createGem(any(Position.class))).thenAnswer(call -> new Gem(call.getArgument(0)));
        spawner = new GemSpawner(factory);
    }

    private static GameSession session(Maze maze, Position heroAt, List<Enemy> enemies,
                                       RandomSource random, double p, int g) {
        Hero hero = new Hero(maze.entrance());
        hero.moveTo(heroAt);
        SessionConfig config = new SessionConfig(maze.id(), "test", 1L, p, g);
        return new GameSession("g1", "Mohamed", config, maze, hero, enemies, UNUSED, random, START);
    }

    /** Open 8x8 room: hero on the entrance, no enemies, 34 free FLOOR cells. */
    private static GameSession openRoom(RandomSource random, double p, int g) {
        Maze maze = TestMazes.openRoom8x8();
        return session(maze, maze.entrance(), List.of(), random, p, g);
    }

    /**
     * Small maze whose only FLOOR cells are (2,1), (2,2) and (3,2). Everything else is a wall,
     * the entrance, a well, the exit or a loophole, none of which may ever receive a gem.
     */
    private static Maze tinyMaze() {
        return TestMazes.fromRows("tiny",
                "######",
                "#S.OE#",
                "#L..L#",
                "######");
    }

    @Test
    void spawnsWhenRandomBelowP() {
        CountingRandomSource random = new CountingRandomSource(0.10, 0.0);
        GameSession session = openRoom(random, 0.15, 3);

        Optional<Gem> spawned = spawner.maybeSpawn(session);

        assertTrue(spawned.isPresent());
        assertEquals(new Position(2, 1), spawned.get().position()); // index 0 = first free cell, row-major
        verify(factory, times(1)).createGem(new Position(2, 1));
        assertEquals(1, random.doubleCalls());
        assertEquals(1, random.intCalls());
        assertTrue(session.gems().isEmpty(), "the spawner only decides; the engine adds the gem");
    }

    @Test
    void picksCellByRandomIndexInRowMajorOrder() {
        // 34 free cells: row 1 has 5, rows 2-5 have 6 each. Index (int) (0.5 * 34) = 17 is the first cell of row 4.
        CountingRandomSource random = new CountingRandomSource(0.0, 0.5);
        GameSession session = openRoom(random, 0.15, 3);

        Optional<Gem> spawned = spawner.maybeSpawn(session);

        assertEquals(new Position(1, 4), spawned.orElseThrow().position());
    }

    @Test
    void doesNotSpawnWhenRandomIsNotBelowP() {
        CountingRandomSource random = new CountingRandomSource(0.15); // exactly p: "not below p"
        GameSession session = openRoom(random, 0.15, 3);

        assertTrue(spawner.maybeSpawn(session).isEmpty());
        assertEquals(1, random.doubleCalls());
        assertEquals(0, random.intCalls());
        verify(factory, never()).createGem(any(Position.class));
    }

    @Test
    void probabilityZeroNeverSpawns() {
        CountingRandomSource random = new CountingRandomSource(0.0);
        GameSession session = openRoom(random, 0.0, 3);

        assertTrue(spawner.maybeSpawn(session).isEmpty());
        verify(factory, never()).createGem(any(Position.class));
    }

    @Test
    void probabilityOneSpawnsWheneverRoomAllows() {
        CountingRandomSource random = new CountingRandomSource(0.999, 0.0);
        GameSession session = openRoom(random, 1.0, 3);

        assertTrue(spawner.maybeSpawn(session).isPresent());
    }

    @Test
    void neverMoreThanG() {
        CountingRandomSource random = new CountingRandomSource(0.0, 0.0);
        GameSession session = openRoom(random, 1.0, 2);
        session.addGem(new Gem(new Position(2, 1)));
        session.addGem(new Gem(new Position(3, 1)));

        assertTrue(spawner.maybeSpawn(session).isEmpty());
        assertEquals(1, random.doubleCalls(), "the probability draw still happens exactly once");
        assertEquals(0, random.intCalls(), "no cell is chosen when the board is full");
        verify(factory, never()).createGem(any(Position.class));
    }

    @Test
    void spawnsWhileBelowG() {
        CountingRandomSource random = new CountingRandomSource(0.0, 0.0);
        GameSession session = openRoom(random, 1.0, 3);
        session.addGem(new Gem(new Position(2, 1)));
        session.addGem(new Gem(new Position(3, 1)));

        Optional<Gem> spawned = spawner.maybeSpawn(session);

        assertEquals(new Position(4, 1), spawned.orElseThrow().position()); // first cell not already holding a gem
    }

    @Test
    void onlyOnFreeFloorCells() {
        Maze maze = tinyMaze();
        // hero on (2,1) and an enemy on (2,2): the only free FLOOR cell left is (3,2).
        CountingRandomSource random = new CountingRandomSource(0.0, 0.0);
        GameSession session = session(maze, new Position(2, 1), List.of(new Enemy(0, new Position(2, 2))),
                random, 1.0, 3);

        Optional<Gem> spawned = spawner.maybeSpawn(session);

        assertEquals(new Position(3, 2), spawned.orElseThrow().position());
        verify(factory).createGem(new Position(3, 2));
    }

    @Test
    void noFreeCell_returnsEmpty_withoutDrawingAnIndex() {
        Maze maze = tinyMaze();
        CountingRandomSource random = new CountingRandomSource(0.0, 0.0);
        GameSession session = session(maze, new Position(2, 1), List.of(new Enemy(0, new Position(2, 2))),
                random, 1.0, 3);
        session.addGem(new Gem(new Position(3, 2))); // the last free cell now holds a gem

        assertTrue(spawner.maybeSpawn(session).isEmpty());
        assertEquals(1, random.doubleCalls());
        assertEquals(0, random.intCalls());
        verify(factory, never()).createGem(any(Position.class));
    }

    @Test
    void sameDrawsGiveSameCell() {
        GameSession first = openRoom(new CountingRandomSource(0.01, 0.73), 0.15, 3);
        GameSession second = openRoom(new CountingRandomSource(0.01, 0.73), 0.15, 3);

        assertEquals(spawner.maybeSpawn(first).orElseThrow().position(),
                spawner.maybeSpawn(second).orElseThrow().position());
    }
}
