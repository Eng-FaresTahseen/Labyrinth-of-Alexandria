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

    /** Places level.enemyCount() enemies on distinct random free FLOOR cells. */
    List<Enemy> createEnemies(Maze maze, LevelDescriptor level, RandomSource random);

    Gem createGem(Position position);
}
