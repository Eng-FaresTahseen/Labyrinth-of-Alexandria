package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Position;

import java.util.List;

/**
 * Mutable HUD state of one game. It lives only inside {@link HudProjector} and is updated
 * from events alone; the outside world only ever sees an immutable {@link HudSnapshot}.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 08</p>
 */
class HudState {

    int lives;
    Position position;
    int turn;
    int gemsCollected;
    final String levelId;
    final List<Position> exits;

    /**
     * Creates a new {@code HudState}.
     *
     * @param lives    lives at the start of the game
     * @param position hero position at the start of the game
     * @param exits    every exit of the maze, in maze order (used by the compass)
     * @param levelId  id of the level being played
     */
    HudState(int lives, Position position, List<Position> exits, String levelId) {
        this.lives = lives;
        this.position = position;
        this.exits = List.copyOf(exits);
        this.levelId = levelId;
    }
}
