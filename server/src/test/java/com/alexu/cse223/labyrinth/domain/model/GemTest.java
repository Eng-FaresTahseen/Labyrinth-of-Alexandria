package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GemTest {

    @Test
    void newGem_keepsPosition() {
        assertEquals(new Position(3, 3), new Gem(new Position(3, 3)).position());
    }

    @Test
    void constructor_rejectsNullPosition() {
        assertThrows(NullPointerException.class, () -> new Gem(null));
    }
}