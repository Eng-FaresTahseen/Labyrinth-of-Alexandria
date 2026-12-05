package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.creation.MazeCatalogue;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import java.util.Optional;

/**
 * GoF Singleton: private constructor, static nested Holder, ConcurrentHashMap. Also holds the MazeCatalogue.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 10</p>
 */
public class GameRegistry implements GameRepository {

    // TODO: private constructor, private static class Holder, public static GameRegistry getInstance(),
    //       MazeCatalogue mazeCatalogue()  (see diagram 10 and pattern-table.md)

    @Override
    public void save(GameSession session) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public Optional<GameSession> find(String id) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public void remove(String id) {
        throw new UnsupportedOperationException("TODO");
    }

    // ---- SIGNATURES (stub): added by the Leader so the project compiles. Replace every body. ----
    private GameRegistry() {
        // TODO build the MazeCatalogue from the shipped sources
    }

    public static GameRegistry getInstance() {
        throw new UnsupportedOperationException("TODO");
    }

    public MazeCatalogue mazeCatalogue() {
        throw new UnsupportedOperationException("TODO");
    }

}
