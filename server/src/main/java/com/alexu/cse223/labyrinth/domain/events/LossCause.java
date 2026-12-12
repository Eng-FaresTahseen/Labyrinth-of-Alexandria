package com.alexu.cse223.labyrinth.domain.events;

/**
 * Why the hero lost a life, carried by {@link LifeLost}.
 *
 * <p>Owner: Role 1 (Model + Events) · UML: diagram 08</p>
 */
public enum LossCause {
    /** The hero and an enemy ended up on the same cell, whoever walked into whom. */
    ENEMY,
    /** The hero stepped into a WELL. */
    WELL
}
