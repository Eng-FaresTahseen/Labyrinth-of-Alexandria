package com.alexu.cse223.labyrinth.domain.model;

/**
 * Strategy interface for enemy movement. Lives in model so GameSession can hold it (D17).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 06</p>
 */
public interface EnemyMovementStrategy {

    /** @return id, display name and enemy count of the level this strategy implements */
    LevelDescriptor levelDescriptor();


    /**
     * Chooses the next cell for one enemy.
     *
     * @param from the enemy's current position
     * @param ctx  the maze, the hero's position, the cells held by the other enemies
     *             and the game's random source
     * @return the next cell for the enemy at {@code from}; {@code from} itself
     *         if there is no legal move
     */
    Position nextPosition(Position from, MovementContext ctx);

    /**
     * Tells whether this strategy never draws from {@link MovementContext#random()}, so that an enemy's next
     * cell depends only on the maze, the hero's cell and the other enemies' cells. A game with a deterministic
     * strategy can be searched exhaustively, which is how the session builder makes sure a start is winnable.
     *
     * @return true if {@link #nextPosition} never uses the random source; false by default
     */
    default boolean isDeterministic() {
        return false;
    }
}
