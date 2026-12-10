package com.alexu.cse223.labyrinth.domain.creation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

/**
 * Default implementation of InhabitantFactory.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class DefaultInhabitantFactory implements InhabitantFactory {

    /** Creates the DefaultInhabitantFactory with its default settings; it keeps no state outside its own fields. */
    public DefaultInhabitantFactory() {
    }

    private static final int MIN_ENEMY_ENTRANCE_DISTANCE = 4;

    /** {@inheritDoc} */
    @Override
    public List<Enemy> createEnemies(Maze maze, LevelDescriptor level, RandomSource random) {
        Objects.requireNonNull(maze, "maze must not be null");
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(random, "random source must not be null");

        int enemyCount = level.enemyCount();
        if (enemyCount < 2) {
            throw new IllegalArgumentException("A level must have at least two enemies");
        }

        Position entrance = maze.entrancePosition();
        List<Position> floorPositions = maze.freeFloorCells();
        List<Position> availablePositions = new ArrayList<>();
        for (Position position : floorPositions) {
            if (position.manhattanTo(entrance) >= MIN_ENEMY_ENTRANCE_DISTANCE) {
                availablePositions.add(position);
            }
        }
        if (enemyCount > availablePositions.size()) {
            availablePositions = floorPositions;
        }
        if (enemyCount > availablePositions.size()) {
            throw new IllegalArgumentException(
                    "Level requires " + enemyCount + " enemies, but the maze has only "
                            + availablePositions.size() + " free FLOOR cells");
        }

        List<Enemy> enemies = new ArrayList<>(enemyCount);
        for (int id = 0; id < enemyCount; id++) {
            int positionIndex = random.nextInt(availablePositions.size());
            Position position = availablePositions.remove(positionIndex);
            enemies.add(new Enemy(id, position));
        }
        return List.copyOf(enemies);
    }

    /** {@inheritDoc} */
    @Override
    public Gem createGem(Position position) {
        return new Gem(Objects.requireNonNull(position, "position must not be null"));
    }
}
