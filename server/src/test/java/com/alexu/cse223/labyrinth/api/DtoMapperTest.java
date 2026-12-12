package com.alexu.cse223.labyrinth.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.alexu.cse223.labyrinth.api.dto.EventDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.api.dto.ScoreDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequest;
import com.alexu.cse223.labyrinth.domain.events.GameEnded;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.LifeLost;
import com.alexu.cse223.labyrinth.domain.events.LossCause;
import com.alexu.cse223.labyrinth.domain.events.TeleportedThroughLoophole;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Score;
import com.alexu.cse223.labyrinth.facade.StartGameCommand;

/** Plain unit tests of the assembler: no Spring, no server. */
class DtoMapperTest {

    private final DtoMapper mapper = new DtoMapper();

    /** Event with a static, a null, a list and an inherited field, to exercise every branch of the generic mapping. */
    static class RichEvent extends GameEvent {
        static final int IGNORED = 1;
        private final Position at = new Position(3, 4);
        private final Position nothing = null;
        private final LossCause cause = LossCause.WELL;
        private final List<Object> trail = List.of(new Position(1, 1), LossCause.ENEMY, "text");

        RichEvent() {
            super("g1", 5);
        }
    }

    @Test
    void toCommand_nullRequest_rejected() {
        assertThrows(IllegalArgumentException.class, () -> mapper.toCommand(null));
    }

    @Test
    void toCommand_blankLevel_rejected() {
        assertThrows(IllegalArgumentException.class,
                () -> mapper.toCommand(new StartGameRequest("A", "m", " ", null)));
    }

    @Test
    void toCommand_nullMaze_rejected() {
        assertThrows(IllegalArgumentException.class,
                () -> mapper.toCommand(new StartGameRequest("A", null, "easy", null)));
    }

    @Test
    void toCommand_trimsNameAndKeepsSeed() {
        StartGameCommand c = mapper.toCommand(new StartGameRequest("  Ana ", "m", "easy", 7L));

        assertEquals(new StartGameCommand("Ana", "m", "easy", 7L), c);
    }

    @Test
    void toCommand_nullNameDefaultsToPlayer() {
        assertEquals("Player", mapper.toCommand(new StartGameRequest(null, "m", "easy", null)).playerName());
    }

    @Test
    void event_simpleFieldsAndEnumAndPosition() {
        EventDto dto = mapper.toDto(new LifeLost("g1", 2, LossCause.ENEMY, 2, new Position(1, 1)));

        assertEquals("LifeLost", dto.type());
        Map<String, Object> p = dto.payload();
        assertEquals("g1", p.get("gameId"));
        assertEquals(2, p.get("turn"));
        assertEquals("ENEMY", p.get("cause"));
        assertEquals(2, p.get("livesLeft"));
        assertEquals(new PositionDto(1, 1), p.get("respawnAt"));
    }

    @Test
    void event_teleportCarriesBothPositions() {
        EventDto dto = mapper.toDto(new TeleportedThroughLoophole("g1", 1, new Position(0, 0), new Position(9, 9)));

        assertEquals(new PositionDto(0, 0), dto.payload().get("from"));
        assertEquals(new PositionDto(9, 9), dto.payload().get("to"));
    }

    @Test
    void event_scoreIsConverted() {
        EventDto dto = mapper.toDto(new GameEnded("g1", 8, GameStatus.WON, new Score(2, 8, 3, Duration.ofSeconds(90))));

        assertEquals("WON", dto.payload().get("status"));
        assertEquals(new ScoreDto(2, 8, 3, 90), dto.payload().get("score"));
    }

    @Test
    void event_listsStaticAndNullFieldsAreHandled() {
        Map<String, Object> p = mapper.toDto(new RichEvent()).payload();

        assertEquals(new PositionDto(3, 4), p.get("at"));
        assertNull(p.get("nothing"));
        assertEquals("WELL", p.get("cause"));
        assertEquals(List.of(new PositionDto(1, 1), "ENEMY", "text"), p.get("trail"));
        assertTrue(!p.containsKey("IGNORED"));
    }

    @Test
    void event_syntheticFieldsAreSkipped() {
        // an anonymous class declared in an instance method captures a synthetic this$0 field
        GameEvent anonymous = new GameEvent("g2", 1) {
        };

        assertEquals(Map.of("gameId", "g2", "turn", 1), mapper.toDto(anonymous).payload());
    }
}
