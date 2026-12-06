package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.List;

/**
 * Factory: the only place that creates Enemy and Gem.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public interface InhabitantFactory {

    /**
     * Creates the enemies for a level on distinct free FLOOR cells.
     *
     * @param maze maze whose free FLOOR cells are used
     * @param level descriptor providing the required enemy count
     * @param random injected source of randomness
     * @return the created enemies
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if the level requires fewer than two enemies or
     *         more enemies than there are free FLOOR cells
     */
    List<Enemy> createEnemies(Maze maze, LevelDescriptor level, RandomSource random);

    /**
     * Creates a gem at the specified position.
     *
     * @param position position occupied by the gem
     * @return the created gem
     * @throws NullPointerException if {@code position} is null
     */
    Gem createGem(Position position);
}
