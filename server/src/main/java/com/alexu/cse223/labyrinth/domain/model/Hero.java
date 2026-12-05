package com.alexu.cse223.labyrinth.domain.model;

/**
 * The explorer: position and lives.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public class Hero {
    public static final int START_LIVES = 3;
    public static final int MAX_LIVES = 5;

    // TODO public API (see the diagram):
    //   moveTo(Position)
    //   loseLife()
    //   gainLife()  -> min(lives + 1, MAX_LIVES)
    //   respawnAt(Position)
    //   boolean isAlive()
    //   Position position(), int lives()
}
