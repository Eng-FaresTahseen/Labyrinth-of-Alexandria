package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;

class MazeBuilderTest {

    @Test
    void buildsValidatedMazeWithLinkedLoopholes() {
        Position entrance = new Position(1, 1);
        Position exit = new Position(1, 2);
        Position firstLoophole = new Position(3, 3);
        Position secondLoophole = new Position(6, 6);

        Maze maze = new MazeBuilder()
                .id("test-maze")
                .name("Test Maze")
                .size(8, 8)
                .cell(entrance, CellType.ENTRANCE)
                .cell(exit, CellType.EXIT)
                .cell(firstLoophole, CellType.LOOPHOLE)
                .cell(secondLoophole, CellType.LOOPHOLE)
                .linkLoopholes(firstLoophole, secondLoophole)
                .build();

        assertEquals("test-maze", maze.id());
        assertEquals(8, maze.width());
        assertEquals(8, maze.height());
        assertEquals(entrance, maze.entrance());
        assertEquals(exit, maze.exits().get(0));
        assertEquals(secondLoophole, maze.loopholePartner(firstLoophole));
        assertEquals(firstLoophole, maze.loopholePartner(secondLoophole));
    }

    @Test
    void buildRejectsMazeWithoutAnExit() {
        MazeBuilder builder = new MazeBuilder()
                .id("invalid-maze")
                .name("Invalid Maze")
                .size(8, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE);

        assertThrows(InvalidMazeException.class, builder::build);
    }
}
