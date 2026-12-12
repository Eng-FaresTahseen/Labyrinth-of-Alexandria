package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Tests the adapter with the shipped legacy maze.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
class LegacyTextMazeAdapterTest {

    private static final String RESOURCE = "/mazes/catacomb-legacy.txt";
    private static final Position FIRST_A = new Position(19, 1);
    private static final Position SECOND_A = new Position(1, 13);

    @Test
    void loadsCatacombLegacy() {
        LegacyTextMazeAdapter source = source();

        Maze maze = source.load();

        assertEquals("catacomb-legacy", source.id());
        assertEquals("catacomb-legacy", maze.id());
        assertEquals(21, maze.width());
        assertEquals(15, maze.height());
        assertEquals(1, maze.exits().size());
    }

    @Test
    void letterPairsBecomeLoopholes() {
        Maze maze = source().load();

        assertEquals(CellType.LOOPHOLE, maze.cellAt(FIRST_A));
        assertEquals(CellType.LOOPHOLE, maze.cellAt(SECOND_A));
        assertEquals(SECOND_A, maze.loopholePartner(FIRST_A));
        assertEquals(FIRST_A, maze.loopholePartner(SECOND_A));
    }

    private static LegacyTextMazeAdapter source() {
        return new LegacyTextMazeAdapter(new LegacyTextMazeReader(), RESOURCE);
    }
}
