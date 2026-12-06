package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnemyTest {

    @Test
    void newEnemy_keepsIdAndPosition() {
        Enemy e = new Enemy(2, new Position(4, 5));
        assertEquals(2, e.id());
        assertEquals(new Position(4, 5), e.position());
    }

    @Test
    void moveTo_changesPositionButNotId() {
        Enemy e = new Enemy(0, new Position(1, 1));
        e.moveTo(new Position(1, 2));
        assertEquals(new Position(1, 2), e.position());
        assertEquals(0, e.id());
    }

    @Test
    void moveTo_samePositionKeepsEnemyInPlace() {
        Enemy e = new Enemy(0, new Position(1, 1));
        e.moveTo(e.position());
        assertEquals(new Position(1, 1), e.position());
    }

    @Test
    void constructor_rejectsNullPosition() {
        assertThrows(NullPointerException.class, () -> new Enemy(0, null));
    }

    @Test
    void moveTo_rejectsNull() {
        Enemy e = new Enemy(0, new Position(1, 1));
        assertThrows(NullPointerException.class, () -> e.moveTo(null));
    }
}