package com.alexu.cse223.labyrinth.domain.repository;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.domain.model.GameSession;

class GameRegistryTest {

    @Test
    void getInstanceReturnsTheSameRegistryAndCatalogue() {
        GameRegistry first = GameRegistry.getInstance();
        GameRegistry second = GameRegistry.getInstance();

        assertSame(first, second);
        assertSame(first.mazeCatalogue(), second.mazeCatalogue());
    }

    @Test
    void savesFindsOverwritesAndRemovesSessions() {
        GameRegistry registry = GameRegistry.getInstance();
        String id = UUID.randomUUID().toString();
        GameSession first = mock(GameSession.class);
        GameSession replacement = mock(GameSession.class);
        when(first.id()).thenReturn(id);
        when(replacement.id()).thenReturn(id);

        registry.save(first);
        assertSame(first, registry.find(id).orElseThrow());

        registry.save(replacement);
        assertSame(replacement, registry.find(id).orElseThrow());

        registry.remove(id);
        assertTrue(registry.find(id).isEmpty());
    }
}
