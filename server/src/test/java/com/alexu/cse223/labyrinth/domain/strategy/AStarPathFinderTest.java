package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.testsupport.TestMazes;

/** Tests of {@link AStarPathFinder}. Owner: Role 3 (Strategies) · UML: diagram 06 */
class AStarPathFinderTest {

    private final AStarPathFinder astar = new AStarPathFinder();

    /** A vertical wall at x = 3 with its only gap on row 3. */
    private static Maze wallWithGap() {
        return TestMazes.fromRows("wall-gap",
                "########",
                "#..#..S#",
                "#..#...#",
                "#......#",
                "#E######");
    }

    @Test
    void shortestPath_aroundWalls() {
        Maze maze = wallWithGap();
        Position from = new Position(1, 1);
        Position to = new Position(4, 1);

        List<Position> path = astar.shortestPath(maze, from, to);

        assertEquals(8, path.size()); // 7 steps, both ends included
        assertEquals(from, path.get(0));
        assertEquals(to, path.get(path.size() - 1));
        for (int i = 0; i < path.size(); i++) {
            assertNotEquals(CellType.WALL, maze.cellAt(path.get(i)));
            if (i > 0) {
                assertEquals(1, path.get(i - 1).manhattanTo(path.get(i)), "steps must be adjacent");
            }
        }
    }

    @Test
    void unreachable_returnsEmpty() {
        Maze maze = TestMazes.fromRows("split",
                "########",
                "#S.#..E#",
                "########");
        assertTrue(astar.shortestPath(maze, new Position(1, 1), new Position(6, 1)).isEmpty());
    }

    @Test
    void sameStartAndTarget_returnsSingleCell() {
        Position p = new Position(2, 1);
        assertEquals(List.of(p), astar.shortestPath(TestMazes.corridorWithWell(), p, p));
    }

    @Test
    void outsideTheGrid_returnsEmpty() {
        Maze maze = TestMazes.corridorWithWell();
        assertTrue(astar.shortestPath(maze, new Position(-1, 1), new Position(2, 1)).isEmpty());
        assertTrue(astar.shortestPath(maze, new Position(1, 1), new Position(99, 1)).isEmpty());
    }

    @Test
    void defaultOverload_walksOverNonWallCellsIncludingWell() {
        Maze maze = TestMazes.corridorWithWell();
        List<Position> path = astar.shortestPath(maze, maze.entrance(), maze.exits().get(0));
        assertEquals(6, path.size());
        assertTrue(path.contains(new Position(4, 1)), "the WELL is not a WALL, so the validator path crosses it");
    }

    @Test
    void passablePredicate_isRespected() {
        Maze maze = TestMazes.corridorWithWell();
        List<Position> path = astar.shortestPath(maze, new Position(1, 1), new Position(6, 1),
                p -> maze.cellAt(p) == CellType.FLOOR || maze.cellAt(p) == CellType.EXIT);
        assertTrue(path.isEmpty(), "the only route crosses the WELL, which the predicate forbids");
    }

    @Test
    void passablePredicate_isNotAppliedToTheStartCell() {
        Maze maze = TestMazes.corridorWithWell();
        List<Position> path = astar.shortestPath(maze, new Position(1, 1), new Position(2, 1),
                p -> !p.equals(new Position(1, 1)));
        assertEquals(2, path.size());
    }

    @Test
    void targetThatIsNotPassable_returnsEmpty() {
        Maze maze = TestMazes.openRoom8x8();
        assertTrue(astar.shortestPath(maze, new Position(1, 1), new Position(3, 3),
                p -> !p.equals(new Position(3, 3))).isEmpty());
    }

    @Test
    void sameInput_givesSamePath() {
        Maze maze = TestMazes.openRoom8x8();
        assertEquals(astar.shortestPath(maze, new Position(1, 1), new Position(6, 6)),
                astar.shortestPath(maze, new Position(1, 1), new Position(6, 6)));
    }

    @Test
    void nullArguments_areRejected() {
        Maze maze = TestMazes.openRoom8x8();
        Position p = new Position(1, 1);
        assertThrows(NullPointerException.class, () -> astar.shortestPath(null, p, p));
        assertThrows(NullPointerException.class, () -> astar.shortestPath(maze, null, p));
        assertThrows(NullPointerException.class, () -> astar.shortestPath(maze, p, null));
        assertThrows(NullPointerException.class, () -> astar.shortestPath(maze, p, p, null));
    }

    @Test
    void openRoom_pathLengthIsManhattanDistancePlusOne() {
        Maze maze = TestMazes.openRoom8x8();
        Position from = new Position(1, 1);
        Position to = new Position(6, 5);
        assertEquals(from.manhattanTo(to) + 1, astar.shortestPath(maze, from, to).size());
    }
}
