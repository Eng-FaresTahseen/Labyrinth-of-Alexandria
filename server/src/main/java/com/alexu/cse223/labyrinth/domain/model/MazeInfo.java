package com.alexu.cse223.labyrinth.domain.model;

/**
 * Summary of one maze template, as listed by {@code MazeCatalogue.list()} and returned by
 * {@code GET /api/mazes}. It carries only what a player needs to choose a maze, not the grid.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 07</p>
 *
 * @param id     the maze id used in start-game requests (for example "upper-gallery")
 * @param name   the human-readable name shown in the maze picker
 * @param width  the number of columns of the maze
 * @param height the number of rows of the maze
 */
public record MazeInfo(String id, String name, int width, int height) {
}
