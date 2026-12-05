package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import java.util.Optional;

/**
 * Storage of live sessions (in memory now, could be a DB later).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 10</p>
 */
public interface GameRepository {

    void save(GameSession session);

    Optional<GameSession> find(String id);

    void remove(String id);
}
