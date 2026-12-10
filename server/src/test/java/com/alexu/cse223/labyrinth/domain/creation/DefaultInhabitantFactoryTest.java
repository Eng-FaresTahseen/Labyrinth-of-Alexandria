package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.adapter.JsonMazeSource;
import com.alexu.cse223.labyrinth.domain.adapter.LegacyTextMazeAdapter;
import com.alexu.cse223.labyrinth.domain.adapter.LegacyTextMazeReader;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;

class DefaultInhabitantFactoryTest {

    private final DefaultInhabitantFactory factory = new DefaultInhabitantFactory();

    @Test
    void createsRequestedEnemiesOnDistinctFreeFloorCellsUsingInjectedRandomness() {
        Maze maze = createOpenMaze();
        RecordingRandomSource random = new RecordingRandomSource();

        List<Enemy> enemies = factory.createEnemies(
                maze, new LevelDescriptor("normal", "Normal", 3), random);

        assertEquals(3, enemies.size());
        assertEquals(List.of(0, 1, 2), enemies.stream().map(Enemy::id).toList());
        List<Position> positions = enemies.stream().map(Enemy::position).toList();
        assertEquals(positions.size(), new HashSet<>(positions).size());
        for (Position position : positions) {
            assertEquals(CellType.FLOOR, maze.cellAt(position));
        }
        assertEquals(3, random.bounds.size());
    }

    @Test
    void requiresAtLeastTwoEnemiesAndEnoughFloorCells() {
        Maze maze = createOpenMaze();

        assertThrows(IllegalArgumentException.class, () -> factory.createEnemies(
                maze, new LevelDescriptor("one", "One", 1), new RecordingRandomSource()));
        assertThrows(IllegalArgumentException.class, () -> factory.createEnemies(
                maze, new LevelDescriptor("too-many", "Too Many", 64),
                new RecordingRandomSource()));
    }

    @Test
    void keepsEnemiesAtLeastFourManhattanStepsFromEntranceOnShippedMazes() {
        for (Maze maze : shippedMazes()) {
            for (long seed = 0; seed < 10; seed++) {
                List<Enemy> enemies = factory.createEnemies(
                        maze, new LevelDescriptor("test", "Test", 3), new SeededRandomSource(seed));

                assertEquals(3, enemies.size(), maze.id());
                for (Enemy enemy : enemies) {
                    assertEquals(CellType.FLOOR, maze.cellAt(enemy.position()), maze.id());
                    assertTrue(
                            enemy.position().manhattanTo(maze.entrance()) >= 4,
                            maze.id() + " seed " + seed + " spawned too close: " + enemy.position());
                }
            }
        }
    }

    @Test
    void seededSpawnsAreRepeatableOnEveryShippedMaze() {
        for (Maze maze : shippedMazes()) {
            LevelDescriptor level = new LevelDescriptor("test", "Test", 3);

            List<Position> first = factory.createEnemies(
                    maze, level, new SeededRandomSource(42)).stream().map(Enemy::position).toList();
            List<Position> second = factory.createEnemies(
                    maze, level, new SeededRandomSource(42)).stream().map(Enemy::position).toList();

            assertEquals(first, second, maze.id());
        }
    }

    @Test
    void fallsBackToAllFloorCellsWhenTooFewMeetTheMinimumDistance() {
        CellType[][] cells = new CellType[4][5];
        for (CellType[] row : cells) {
            Arrays.fill(row, CellType.WALL);
        }
        cells[1][1] = CellType.ENTRANCE;
        cells[1][2] = CellType.FLOOR;
        cells[1][3] = CellType.FLOOR;
        cells[2][2] = CellType.FLOOR;
        cells[2][3] = CellType.FLOOR;
        cells[3][3] = CellType.EXIT;
        Maze tinyMaze = new Maze("tiny", cells, Map.of());

        List<Enemy> enemies = factory.createEnemies(
                tinyMaze, new LevelDescriptor("tiny", "Tiny", 3), new SeededRandomSource(7));

        assertEquals(3, enemies.size());
        assertEquals(3, enemies.stream().map(Enemy::position).distinct().count());
    }

    @Test
    void createsGemAtRequestedPosition() {
        Position position = new Position(3, 4);

        Gem gem = factory.createGem(position);

        assertEquals(position, gem.position());
    }

    @Test
    void rejectsNullGemPosition() {
        assertThrows(NullPointerException.class, () -> factory.createGem(null));
    }

    private static Maze createOpenMaze() {
        MazeBuilder builder = new MazeBuilder().id("factory-test").name("Factory Test").size(8, 8);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                builder.cell(new Position(x, y), CellType.FLOOR);
            }
        }
        return builder.cell(new Position(0, 0), CellType.ENTRANCE)
                .cell(new Position(7, 7), CellType.EXIT)
                .build();
    }

    private static List<Maze> shippedMazes() {
        return List.of(
                new JsonMazeSource("/mazes/upper-gallery.json").load(),
                new JsonMazeSource("/mazes/burial-chambers.json").load(),
                new LegacyTextMazeAdapter(
                        new LegacyTextMazeReader(), "/mazes/catacomb-legacy.txt").load());
    }

    private static final class RecordingRandomSource implements RandomSource {
        private final List<Integer> bounds = new ArrayList<>();

        @Override
        public int nextInt(int bound) {
            bounds.add(bound);
            return bound - 1;
        }

        @Override
        public double nextDouble() {
            throw new UnsupportedOperationException("Not used by this test");
        }
    }
}
