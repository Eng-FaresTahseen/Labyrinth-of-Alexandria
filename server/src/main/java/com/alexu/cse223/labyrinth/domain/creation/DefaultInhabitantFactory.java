package com.alexu.cse223.labyrinth.domain.creation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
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

    /** Minimum straight-line (Manhattan) distance between a spawn cell and the ENTRANCE. */
    private static final int MIN_ENEMY_ENTRANCE_DISTANCE = 4;

    /** Minimum number of steps the hero needs to walk from the ENTRANCE to a spawn cell (D28). */
    static final int MIN_ENEMY_WALKING_DISTANCE = 6;

    /** Smallest group of connected FLOOR cells an enemy may spawn in, so it can always move (D28). */
    static final int MIN_ENEMY_AREA = 3;

    /**
     * {@inheritDoc}
     *
     * <p>Spawn cells are chosen in tiers, taking the first tier with enough cells (D28):
     * <ol>
     *   <li>FLOOR cells that are at least {@value #MIN_ENEMY_WALKING_DISTANCE} walking steps and
     *       {@value #MIN_ENEMY_ENTRANCE_DISTANCE} Manhattan steps from the ENTRANCE, and that lie in
     *       a group of at least {@value #MIN_ENEMY_AREA} connected FLOOR cells (so the enemy is not
     *       born frozen in a one- or two-cell pocket between a well and a loophole);</li>
     *   <li>the same without the area condition;</li>
     *   <li>FLOOR cells at least {@value #MIN_ENEMY_ENTRANCE_DISTANCE} Manhattan steps away;</li>
     *   <li>every FLOOR cell.</li>
     * </ol>
     * Candidates are kept in row-major order and exactly one {@code nextInt} is drawn per enemy,
     * so a seeded game always places its enemies on the same cells.
     */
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
        Map<Position, Integer> walking = walkingDistances(maze, entrance);
        Map<Position, Integer> area = floorAreaSizes(maze);

        List<Position> farAndRoomy = new ArrayList<>();
        List<Position> far = new ArrayList<>();
        List<Position> notAdjacent = new ArrayList<>();
        for (Position position : floorPositions) {
            boolean manhattanOk = entrance == null
                    || position.manhattanTo(entrance) >= MIN_ENEMY_ENTRANCE_DISTANCE;
            boolean walkingOk = walking.getOrDefault(position, Integer.MAX_VALUE) >= MIN_ENEMY_WALKING_DISTANCE;
            if (manhattanOk) {
                notAdjacent.add(position);
            }
            if (manhattanOk && walkingOk) {
                far.add(position);
                if (area.get(position) >= MIN_ENEMY_AREA) {
                    farAndRoomy.add(position);
                }
            }
        }

        List<Position> availablePositions = floorPositions;
        for (List<Position> tier : List.of(farAndRoomy, far, notAdjacent)) {
            if (tier.size() >= enemyCount) {
                availablePositions = tier;
                break;
            }
        }
        availablePositions = new ArrayList<>(availablePositions);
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


    /**
     * Breadth-first walking distance of every cell the hero can reach from the ENTRANCE, through
     * every cell except WALL and WELL, including the jump from a LOOPHOLE to its partner.
     * Cells she cannot reach are missing from the map (and count as far away).
     */
    private static Map<Position, Integer> walkingDistances(Maze maze, Position entrance) {
        Map<Position, Integer> distance = new HashMap<>();
        if (entrance == null) {
            return distance;
        }
        Deque<Position> queue = new ArrayDeque<>();
        distance.put(entrance, 0);
        queue.add(entrance);
        while (!queue.isEmpty()) {
            Position current = queue.remove();
            int next = distance.get(current) + 1;
            List<Position> neighbours = new ArrayList<>(5);
            for (Direction d : Direction.values()) {
                neighbours.add(current.step(d));
            }
            if (maze.cellAt(current) == CellType.LOOPHOLE) {
                neighbours.add(maze.loopholePartner(current));
            }
            for (Position n : neighbours) {
                if (maze.isInside(n) && !distance.containsKey(n)
                        && maze.cellAt(n) != CellType.WALL && maze.cellAt(n) != CellType.WELL) {
                    distance.put(n, next);
                    queue.add(n);
                }
            }
        }
        return distance;
    }

    /** For every FLOOR cell, the size of the group of FLOOR cells connected to it (enemy ground). */
    private static Map<Position, Integer> floorAreaSizes(Maze maze) {
        Map<Position, Integer> size = new HashMap<>();
        for (Position start : maze.freeFloorCells()) {
            if (size.containsKey(start)) {
                continue;
            }
            List<Position> group = new ArrayList<>();
            Set<Position> seen = new HashSet<>();
            Deque<Position> queue = new ArrayDeque<>();
            seen.add(start);
            queue.add(start);
            while (!queue.isEmpty()) {
                Position current = queue.remove();
                group.add(current);
                for (Direction d : Direction.values()) {
                    Position n = current.step(d);
                    if (maze.isInside(n) && maze.cellAt(n) == CellType.FLOOR && seen.add(n)) {
                        queue.add(n);
                    }
                }
            }
            for (Position p : group) {
                size.put(p, group.size());
            }
        }
        return size;
    }

    /** {@inheritDoc} */
    @Override
    public Gem createGem(Position position) {
        return new Gem(Objects.requireNonNull(position, "position must not be null"));
    }
}
