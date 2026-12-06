package com.alexu.cse223.labyrinth.domain.repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import com.alexu.cse223.labyrinth.domain.adapter.JsonMazeSource;
import com.alexu.cse223.labyrinth.domain.adapter.LegacyTextMazeAdapter;
import com.alexu.cse223.labyrinth.domain.adapter.LegacyTextMazeReader;
import com.alexu.cse223.labyrinth.domain.creation.MazeCatalogue;
import com.alexu.cse223.labyrinth.domain.model.GameSession;

/**
 * GoF Singleton: private constructor, static nested Holder, ConcurrentHashMap. Also holds the MazeCatalogue.
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 10</p>
 */
public class GameRegistry implements GameRepository {
    private final ConcurrentMap<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final MazeCatalogue catalogue;

    private static class Holder {
        private static final GameRegistry INSTANCE = new GameRegistry();
    }

    private GameRegistry() {
        catalogue = new MazeCatalogue(List.of(
                new JsonMazeSource("/mazes/upper-gallery.json"),
                new JsonMazeSource("/mazes/burial-chambers.json"),
                new LegacyTextMazeAdapter(
                        new LegacyTextMazeReader(), "/mazes/catacomb-legacy.txt")));
    }

    public static GameRegistry getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public void save(GameSession session) {
        Objects.requireNonNull(session, "game session must not be null");
        String id = Objects.requireNonNull(session.id(), "game session id must not be null");
        sessions.put(id, session);
    }

    @Override
    public Optional<GameSession> find(String id) {
        Objects.requireNonNull(id, "game id must not be null");
        return Optional.ofNullable(sessions.get(id));
    }

    @Override
    public void remove(String id) {
        Objects.requireNonNull(id, "game id must not be null");
        sessions.remove(id);
    }

    public MazeCatalogue mazeCatalogue() {
        return catalogue;
    }
}
