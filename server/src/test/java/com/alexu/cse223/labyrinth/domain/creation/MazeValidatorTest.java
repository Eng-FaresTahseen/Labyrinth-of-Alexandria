package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Maze validation rules required by the creation contract.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 07</p>
 */
class MazeValidatorTest {

    @Test
    void rejectsUnreachableExit() {
        MazeBuilder builder = baseMaze(8, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE)
                .cell(new Position(6, 6), CellType.EXIT);

        assertThrows(InvalidMazeException.class, builder::build);
    }

    @Test
    void rejectsTwoEntrances() {
        MazeBuilder builder = baseMaze(8, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE)
                .cell(new Position(1, 2), CellType.ENTRANCE)
                .cell(new Position(1, 3), CellType.EXIT);

        assertThrows(InvalidMazeException.class, builder::build);
    }

    @Test
    void rejectsNoExit() {
        MazeBuilder builder = baseMaze(8, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE);

        assertThrows(InvalidMazeException.class, builder::build);
    }

    @Test
    void rejectsUnpairedLoophole() {
        MazeBuilder builder = baseMaze(8, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE)
                .cell(new Position(1, 2), CellType.EXIT)
                .cell(new Position(3, 3), CellType.LOOPHOLE);

        assertThrows(InvalidMazeException.class, builder::build);
    }

    @Test
    void rejectsSizeOutOfRange() {
        MazeBuilder builder = baseMaze(7, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE)
                .cell(new Position(1, 2), CellType.EXIT);

        assertThrows(InvalidMazeException.class, builder::build);
    }

    private static MazeBuilder baseMaze(int width, int height) {
        return new MazeBuilder()
                .id("validator-test")
                .name("Validator test")
                .size(width, height);
    }
}
