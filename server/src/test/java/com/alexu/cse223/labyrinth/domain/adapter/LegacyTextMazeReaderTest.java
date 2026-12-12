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

        assertEquals(15, grid.length);
        assertArrayEquals("#####################".toCharArray(), grid[0]);
        assertArrayEquals("#S....#....O.......A#".toCharArray(), grid[1]);
        assertArrayEquals("#A......#..........E#".toCharArray(), grid[13]);
    }

    @Test
    void readGridRejectsMissingResource() {
        assertThrows(
                InvalidMazeException.class,
                () -> new LegacyTextMazeReader().readGrid("/mazes/missing.txt"));
    }
}
