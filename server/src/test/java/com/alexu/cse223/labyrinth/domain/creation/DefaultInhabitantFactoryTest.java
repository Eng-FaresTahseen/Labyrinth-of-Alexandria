package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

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
