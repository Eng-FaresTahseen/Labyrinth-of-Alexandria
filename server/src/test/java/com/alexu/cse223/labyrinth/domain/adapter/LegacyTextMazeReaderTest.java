package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;

class LegacyTextMazeReaderTest {

    @Test
    void readGridSkipsCommentLinesAndReturnsRawRows() {
        char[][] grid = new LegacyTextMazeReader().readGrid("/mazes/catacomb-legacy.txt");

        assertEquals(8, grid.length);
        assertArrayEquals("##########".toCharArray(), grid[0]);
        assertArrayEquals("#S..#....#".toCharArray(), grid[1]);
        assertArrayEquals("#.##.###E#".toCharArray(), grid[6]);
    }

    @Test
    void readGridRejectsMissingResource() {
        assertThrows(
                InvalidMazeException.class,
                () -> new LegacyTextMazeReader().readGrid("/mazes/missing.txt"));
    }
}
