package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.UnknownMazeException;

class MazeCatalogueTest {

    @Test
    void loadsSourcesOnceAndListsTheirSummaries() {
        TestMazeSource first = new TestMazeSource(createMaze("first", "First Maze"));
        TestMazeSource second = new TestMazeSource(createMaze("second", "Second Maze"));
        MazeCatalogue catalogue = new MazeCatalogue(List.of(first, second));

        assertEquals(1, first.loadCount);
        assertEquals(1, second.loadCount);
        assertEquals(List.of(
                new MazeInfo("first", "First Maze", 8, 8),
                new MazeInfo("second", "Second Maze", 8, 8)), catalogue.list());
    }

    @Test
    void loadReturnsACopyAndRejectsUnknownIds() {
        Maze template = createMaze("known", "Known Maze");
        MazeCatalogue catalogue = new MazeCatalogue(List.of(new TestMazeSource(template)));

        Maze firstLoad = catalogue.load("known");
        Maze secondLoad = catalogue.load("known");

        assertNotSame(template, firstLoad);
        assertNotSame(firstLoad, secondLoad);
        assertThrows(UnknownMazeException.class, () -> catalogue.load("missing"));
    }

    @Test
    void rejectsDuplicateMazeIds() {
        TestMazeSource first = new TestMazeSource(createMaze("duplicate", "First"));
        TestMazeSource second = new TestMazeSource(createMaze("duplicate", "Second"));

        assertThrows(IllegalArgumentException.class, () -> new MazeCatalogue(List.of(first, second)));
        assertEquals(0, second.loadCount);
    }

    private static Maze createMaze(String id, String name) {
        return new MazeBuilder()
                .id(id)
                .name(name)
                .size(8, 8)
                .cell(new Position(1, 1), CellType.ENTRANCE)
                .cell(new Position(2, 1), CellType.EXIT)
                .build();
    }

    private static final class TestMazeSource implements MazeSource {
        private final Maze maze;
        private int loadCount;

        private TestMazeSource(Maze maze) {
            this.maze = maze;
        }

        @Override
        public String id() {
            return maze.id();
        }

        @Override
        public Maze load() {
            loadCount++;
            return maze;
        }
    }
}
