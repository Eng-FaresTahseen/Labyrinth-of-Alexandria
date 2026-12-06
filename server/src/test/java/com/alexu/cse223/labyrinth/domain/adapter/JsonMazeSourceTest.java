package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Tests for the shipped JSON maze resources.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
class JsonMazeSourceTest {

    @Test
    void loadsBothShippedMazes() {
        assertMaze("/mazes/upper-gallery.json", "upper-gallery", 12, 10, 1);
        assertMaze("/mazes/burial-chambers.json", "burial-chambers", 15, 13, 2);
    }

    private static void assertMaze(
            String resource,
            String expectedId,
            int expectedWidth,
            int expectedHeight,
            int expectedExitCount) {
        JsonMazeSource source = new JsonMazeSource(resource);
        Maze maze = source.load();

        assertEquals(expectedId, source.id());
        assertEquals(expectedId, maze.id());
        assertEquals(expectedWidth, maze.width());
        assertEquals(expectedHeight, maze.height());
        assertEquals(expectedExitCount, maze.exits().size());
    }
}
