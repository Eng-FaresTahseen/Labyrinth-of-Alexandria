package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Score;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Each event keeps exactly the fields it was built with, and the base fields are checked. */
class GameEventsTest {

    private static final Position A = new Position(1, 1);
    private static final Position B = new Position(2, 1);

    @Test
    void baseFields_areKept() {
        GameEvent e = new TurnCompleted("game-1", 7);
        assertEquals("game-1", e.gameId());
        assertEquals(7, e.turn());
    }

    @Test
    void gameId_mustNotBeNull() {
        assertThrows(NullPointerException.class, () -> new TurnCompleted(null, 1));
    }

    @Test
    void gameStarted_keepsFields_andCopiesExits() {
        List<Position> exits = new ArrayList<>(List.of(B));
        GameStarted e = new GameStarted("g", 0, 3, A, exits, "hard");
        exits.add(A);

        assertEquals(3, e.lives());
        assertEquals(A, e.hero());
        assertEquals(List.of(B), e.exits());
        assertEquals("hard", e.levelId());
        assertThrows(UnsupportedOperationException.class, () -> e.exits().add(A));
    }

    @Test
    void heroMoved_keepsFields() {
        HeroMoved e = new HeroMoved("g", 1, A, B);
        assertEquals(A, e.from());
        assertEquals(B, e.to());
    }

    @Test
    void lifeLost_keepsFields() {
        LifeLost e = new LifeLost("g", 5, LossCause.WELL, 1, A);
        assertEquals(LossCause.WELL, e.cause());
        assertEquals(1, e.livesLeft());
        assertEquals(A, e.respawnAt());
        assertEquals(5, e.turn());
    }

    @Test
    void gemCollected_keepsFields() {
        GemCollected e = new GemCollected("g", 2, 4, 1);
        assertEquals(4, e.lives());
        assertEquals(1, e.gemsCollected());
    }

    @Test
    void gemSpawned_keepsField() {
        assertEquals(B, new GemSpawned("g", 2, B).at());
    }

    @Test
    void teleported_keepsFields() {
        TeleportedThroughLoophole e = new TeleportedThroughLoophole("g", 3, A, B);
        assertEquals(A, e.from());
        assertEquals(B, e.to());
    }

    @Test
    void gameEnded_keepsFields() {
        Score score = new Score(2, 10, 1, Duration.ofSeconds(30));
        GameEnded e = new GameEnded("g", 10, GameStatus.LOST, score);
        assertEquals(GameStatus.LOST, e.status());
        assertEquals(score, e.score());
    }

    @Test
    void requiredFields_mustNotBeNull() {
        assertThrows(NullPointerException.class, () -> new HeroMoved("g", 1, null, B));
        assertThrows(NullPointerException.class, () -> new LifeLost("g", 1, null, 2, A));
        assertThrows(NullPointerException.class, () -> new GemSpawned("g", 1, null));
        assertThrows(NullPointerException.class, () -> new GameEnded("g", 1, GameStatus.WON, null));
    }

    @Test
    void gameDeleted_isAnEvent() {
        GameEvent e = new GameDeleted("g", 4);
        assertEquals("g", e.gameId());
    }
}
