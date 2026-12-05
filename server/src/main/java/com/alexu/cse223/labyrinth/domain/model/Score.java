package com.alexu.cse223.labyrinth.domain.model;

import java.time.Duration;

/**
 * Final score: gems, turns, lives left, elapsed time (from the injected Clock).
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 05</p>
 */
public record Score(int gemsCollected, int turnsTaken, int livesRemaining, Duration elapsed) {
}
