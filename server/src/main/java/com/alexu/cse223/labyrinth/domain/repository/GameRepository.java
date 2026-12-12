package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.model.GameSession;
import java.util.Optional;

/**
 * Storage of live sessions (in memory now, could be a DB later).
 *
 * <p>Owner: Role 4 (Creation + Repository + Mazes) · UML: diagram 10</p>
 */
public interface GameRepository {

    /**
     * Stores a live session, replacing any session already stored under its id.
     *
     * @param session session to store
     */
    void save(GameSession session);

    /**
     * Finds a live session by id.
     *
     * @param id session id
     * @return the session if it is stored, otherwise empty
     */
    Optional<GameSession> find(String id);

    /**
     * Removes the session with the supplied id if it exists.
     *
     * @param id session id
     */
    void remove(String id);
}
