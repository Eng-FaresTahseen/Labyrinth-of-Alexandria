package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;

/**
 * Final score: gems, turns, lives left, elapsed time (from the injected Clock).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 * 
 * @param gemsCollected  number of gems the hero picked up during the game
 * @param turnsTaken     number of turns played; rejected moves do not count
 * @param livesRemaining lives left at the end; 0 when the game was lost
 * @param elapsed        time between the start and the end of the game
 */
public record Score(int gemsCollected, int turnsTaken, int livesRemaining, Duration elapsed) {
}
