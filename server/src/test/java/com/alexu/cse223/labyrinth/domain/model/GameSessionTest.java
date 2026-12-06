package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameSessionTest {

    private static final Instant START = Instant.parse("2026-01-01T10:00:00Z");
    private static final String[] ROWS = {
            "########",
            "#S.L..E#",
            "#.O...L#",
            "########"
    };

    private GameSession session;
    private Hero hero;
    private Enemy enemy;

    private static Maze maze() {
        CellType[][] cells = new CellType[ROWS.length][];
        for (int y = 0; y < ROWS.length; y++) {
            cells[y] = new CellType[ROWS[y].length()];
            for (int x = 0; x < ROWS[y].length(); x++) {
                cells[y][x] = switch (ROWS[y].charAt(x)) {
                    case '#' -> CellType.WALL;
                    case '.' -> CellType.FLOOR;
                    case 'S' -> CellType.ENTRANCE;
                    case 'E' -> CellType.EXIT;
                    case 'O' -> CellType.WELL;
                    default -> CellType.LOOPHOLE;
                };
            }
        }
        Map<Position, Position> pairs = new HashMap<>();
        pairs.put(new Position(3, 1), new Position(6, 2));
        return new Maze("test", cells, pairs);
    }

    @BeforeEach
    void setUp() {
        Maze maze = maze();
        hero = new Hero(maze.entrance());
        enemy = new Enemy(0, new Position(4, 1));
        EnemyMovementStrategy stay = new EnemyMovementStrategy() {
            @Override public LevelDescriptor levelDescriptor() {
                return new LevelDescriptor("stay", "Stay", 1);
            }
            @Override public Position nextPosition(Position from, MovementContext ctx) {
                return from;
            }
        };
        SessionConfig config = new SessionConfig("test", "stay", 42L, 0.15, 3);
        session = new GameSession("g1", "Youssef", config, maze, hero, List.of(enemy),
                stay, new SeededRandomSource(42L), START);
    }

    @Test
    void newSession_isInProgressAtTurnZero() {
        assertEquals(GameStatus.IN_PROGRESS, session.status());
        assertFalse(session.isFinished());
        assertEquals(0, session.turn());
        assertEquals(0, session.gemsCollected());
        assertTrue(session.gems().isEmpty());
        assertTrue(session.endedAt().isEmpty());
    }

    @Test
    void nextTurn_countsTurns() {
        session.nextTurn();
        session.nextTurn();
        assertEquals(2, session.turn());
    }

    @Test
    void enemyAt_findsEnemyOrEmpty() {
        assertSame(enemy, session.enemyAt(new Position(4, 1)).orElseThrow());
        assertTrue(session.enemyAt(new Position(2, 1)).isEmpty());
    }

    @Test
    void enemyAt_followsEnemyMoves() {
        enemy.moveTo(new Position(5, 1));
        assertTrue(session.enemyAt(new Position(4, 1)).isEmpty());
        assertTrue(session.enemyAt(new Position(5, 1)).isPresent());
    }

    @Test
    void enemyPositions_listsEveryEnemyCell() {
        Maze maze = maze();
        Enemy second = new Enemy(1, new Position(2, 2));
        GameSession two = new GameSession("g2", "P", session.config(), maze, new Hero(maze.entrance()),
                List.of(enemy, second), session.strategy(), new SeededRandomSource(1L), START);
        assertEquals(Set.of(new Position(4, 1), new Position(2, 2)), two.enemyPositions());
    }

    @Test
    void addGem_thenGemAt() {
        Gem gem = new Gem(new Position(2, 1));
        session.addGem(gem);
        assertSame(gem, session.gemAt(new Position(2, 1)).orElseThrow());
        assertTrue(session.gemAt(new Position(5, 1)).isEmpty());
    }

    @Test
    void collectGem_removesGemAndCounts() {
        Gem gem = new Gem(new Position(2, 1));
        session.addGem(gem);
        session.collectGem(gem);
        assertTrue(session.gems().isEmpty());
        assertEquals(1, session.gemsCollected());
    }

    @Test
    void collectGem_notOnBoard_throwsAndChangesNothing() {
        Gem stray = new Gem(new Position(2, 1));
        assertThrows(IllegalArgumentException.class, () -> session.collectGem(stray));
        assertEquals(0, session.gemsCollected());
    }

    @Test
    void collectGem_twice_countsOnce() {
        Gem gem = new Gem(new Position(2, 1));
        session.addGem(gem);
        session.collectGem(gem);
        assertThrows(IllegalArgumentException.class, () -> session.collectGem(gem));
        assertEquals(1, session.gemsCollected());
    }

    @Test
    void score_isEmptyWhileInProgress() {
        assertTrue(session.score().isEmpty());
    }

    @Test
    void finish_setsStatusAndScore() {
        session.nextTurn();
        session.nextTurn();
        session.nextTurn();
        Gem gem = new Gem(new Position(2, 1));
        session.addGem(gem);
        session.collectGem(gem);
        hero.loseLife();

        session.finish(GameStatus.WON, START.plusSeconds(90));

        assertTrue(session.isFinished());
        assertEquals(GameStatus.WON, session.status());
        Score score = session.score().orElseThrow();
        assertEquals(1, score.gemsCollected());
        assertEquals(3, score.turnsTaken());
        assertEquals(Hero.START_LIVES - 1, score.livesRemaining());
        assertEquals(Duration.ofSeconds(90), score.elapsed());
    }

    @Test
    void finish_lost_isFinished() {
        session.finish(GameStatus.LOST, START.plusSeconds(5));
        assertEquals(GameStatus.LOST, session.status());
        assertEquals(START.plusSeconds(5), session.endedAt().orElseThrow());
    }

    @Test
    void finish_inProgress_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> session.finish(GameStatus.IN_PROGRESS, START));
        assertFalse(session.isFinished());
    }

    @Test
    void finish_twice_isRejectedAndKeepsFirstResult() {
        session.finish(GameStatus.WON, START.plusSeconds(1));
        assertThrows(IllegalStateException.class, () -> session.finish(GameStatus.LOST, START.plusSeconds(2)));
        assertEquals(GameStatus.WON, session.status());
    }

    @Test
    void snapshot_describesTheGame() {
        session.nextTurn();
        session.addGem(new Gem(new Position(2, 1)));

        GameSnapshot s = session.snapshot();

        assertEquals("g1", s.gameId());
        assertEquals("Youssef", s.playerName());
        assertEquals("stay", s.levelId());
        assertEquals(GameStatus.IN_PROGRESS, s.status());
        assertEquals(1, s.turn());
        assertEquals(8, s.width());
        assertEquals(4, s.height());
        assertEquals(List.of("########", "#S.L..E#", "#.O...L#", "########"), s.grid());
        assertEquals(new Position(1, 1), s.hero());
        assertEquals(Hero.START_LIVES, s.lives());
        assertEquals(List.of(new Position(4, 1)), s.enemies());
        assertEquals(List.of(new Position(2, 1)), s.gems());
        assertNull(s.score());
    }

    @Test
    void snapshot_isNotAffectedByLaterChanges() {
        GameSnapshot before = session.snapshot();
        hero.moveTo(new Position(2, 1));
        enemy.moveTo(new Position(5, 1));
        session.nextTurn();
        session.addGem(new Gem(new Position(2, 2)));

        assertEquals(new Position(1, 1), before.hero());
        assertEquals(List.of(new Position(4, 1)), before.enemies());
        assertEquals(0, before.turn());
        assertTrue(before.gems().isEmpty());
    }

    @Test
    void snapshot_ofFinishedGame_includesScore() {
        session.finish(GameStatus.LOST, START.plusSeconds(10));
        GameSnapshot s = session.snapshot();
        assertEquals(GameStatus.LOST, s.status());
        assertNotNull(s.score());
        assertEquals(Duration.ofSeconds(10), s.score().elapsed());
    }

    @Test
    void constructor_rejectsNulls() {
        Maze maze = maze();
        assertThrows(NullPointerException.class, () -> new GameSession(null, "P", session.config(), maze,
                new Hero(maze.entrance()), List.of(), session.strategy(), new SeededRandomSource(1L), START));
    }
    
    @Test
    void id_returnsTheGivenId() {
        assertEquals("g1", session.id());
    }

    @Test
    void playerName_returnsTheGivenName() {
        assertEquals("Youssef", session.playerName());
    }

    @Test
    void maze_returnsTheSameMazeObject() {
        Maze own = maze();
        GameSession s = new GameSession("g3", "P", session.config(), own, new Hero(own.entrance()),
                List.of(enemy), session.strategy(), new SeededRandomSource(1L), START);
        assertSame(own, s.maze());
        assertEquals("test", s.maze().id());
    }

    @Test
    void hero_returnsTheLiveHero_soChangesAreVisible() {
        assertSame(hero, session.hero());
        hero.loseLife();
        assertEquals(Hero.START_LIVES - 1, session.hero().lives());
    }

    @Test
    void enemies_returnsEnemiesInGivenOrder() {
        Maze m = maze();
        Enemy second = new Enemy(1, new Position(2, 2));
        GameSession two = new GameSession("g2", "P", session.config(), m, new Hero(m.entrance()),
                List.of(enemy, second), session.strategy(), new SeededRandomSource(1L), START);
        assertEquals(List.of(enemy, second), two.enemies());
        assertSame(enemy, two.enemies().get(0));
    }

    @Test
    void enemies_isUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> session.enemies().add(new Enemy(9, new Position(2, 2))));
        assertThrows(UnsupportedOperationException.class, () -> session.enemies().remove(0));
    }

    @Test
    void enemies_isACopy_laterChangesToTheInputListDoNotAffectTheSession() {
        Maze m = maze();
        List<Enemy> input = new java.util.ArrayList<>(List.of(enemy));
        GameSession s = new GameSession("g4", "P", session.config(), m, new Hero(m.entrance()),
                input, session.strategy(), new SeededRandomSource(1L), START);
        input.add(new Enemy(5, new Position(2, 2)));
        assertEquals(1, s.enemies().size());
    }

    @Test
    void random_returnsTheGivenRandomSource() {
        Maze m = maze();
        RandomSource given = new SeededRandomSource(7L);
        GameSession s = new GameSession("g5", "P", session.config(), m, new Hero(m.entrance()),
                List.of(enemy), session.strategy(), given, START);
        assertSame(given, s.random());
    }

    @Test
    void startedAt_returnsTheGivenInstant() {
        assertEquals(START, session.startedAt());
    }
    
    @Test
    void strategy_returnsTheGivenStrategy_andDescribesItsLevel() {
        LevelDescriptor level = session.strategy().levelDescriptor();
        assertEquals("stay", level.id());
        assertEquals("Stay", level.displayName());
        assertEquals(1, level.enemyCount());
    }

    @Test
    void strategy_nextPosition_keepsTheEnemyInPlace() {
        Position from = new Position(4, 1);
        MovementContext ctx = new MovementContext(session.maze(), hero.position(),
                Set.of(), session.random());
        assertEquals(from, session.strategy().nextPosition(from, ctx));
    }
}