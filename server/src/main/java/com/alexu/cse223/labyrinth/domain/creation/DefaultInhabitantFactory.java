package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Gem;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.List;

/**
 * Default implementation of InhabitantFactory.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
public class DefaultInhabitantFactory implements InhabitantFactory {

    @Override
    public List<Enemy> createEnemies(Maze maze, LevelDescriptor level, RandomSource random) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Gem createGem(Position position) {
        throw new UnsupportedOperationException("TODO");
    }
}
