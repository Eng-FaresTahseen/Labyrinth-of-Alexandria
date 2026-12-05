package com.alexu.cse223.labyrinth.domain.model;

/**
 * Summary of a maze for GET /api/mazes.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 07</p>
 */
public record MazeInfo(String id, String name, int width, int height) {
}
