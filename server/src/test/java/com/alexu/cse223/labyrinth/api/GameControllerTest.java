package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.adapter.HudSnapshot;
import com.alexu.cse223.labyrinth.domain.engine.TurnResult;
import com.alexu.cse223.labyrinth.domain.events.HeroMoved;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameFinishedException;
import com.alexu.cse223.labyrinth.domain.model.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.model.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.Score;
import com.alexu.cse223.labyrinth.domain.model.UnknownLevelException;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.UnknownMazeException;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import com.alexu.cse223.labyrinth.facade.StartGameCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest; // Spring Boot 4 location
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web slice only: controllers + mapper + exception handler, with the facade mocked.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
@WebMvcTest(controllers = {GameController.class, CatalogueController.class})
@Import({DtoMapper.class, GameControllerTest.FixedClockConfig.class})
class GameControllerTest {

    static final Instant NOW = Instant.parse("2026-12-13T12:00:00Z");

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        Clock clock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private GameFacade facade;

    private static GameSnapshot snapshot(String id) {
        return new GameSnapshot(id, "Fares", "easy", GameStatus.IN_PROGRESS, 0, 3, 3,
                List.of("###", "S.E", "###"), new Position(0, 1), 3,
                List.of(), List.of(), 0, null);
    }

    private static HudSnapshot hudSnapshot() {
        HudSnapshot hud = mock(HudSnapshot.class);
        when(hud.lives()).thenReturn(3);
        when(hud.position()).thenReturn(new Position(1, 1));
        when(hud.turn()).thenReturn(1);
        when(hud.bearingDegrees()).thenReturn(90.0);
        when(hud.compass8()).thenReturn("E");
        when(hud.gemsCollected()).thenReturn(0);
        when(hud.levelId()).thenReturn("easy");
        return hud;
    }

    private static void assertErrorDto(ResultActions result, int status, String path) throws Exception {
        result.andExpect(status().is(status))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value(path))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void start_returns201() throws Exception {
        when(facade.startGame(any(StartGameCommand.class))).thenReturn(snapshot("g1"));

        mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"Fares\",\"mazeId\":\"upper-gallery\",\"levelId\":\"easy\",\"seed\":42}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/games/g1"))
                .andExpect(jsonPath("$.gameId").value("g1"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.hero.x").value(0))
                .andExpect(jsonPath("$.hero.y").value(1))
                .andExpect(jsonPath("$.grid[1]").value("S.E"));

        verify(facade).startGame(new StartGameCommand("Fares", "upper-gallery", "easy", 42L));
    }

    @Test
    void start_unknownMaze_404_ErrorDto() throws Exception {
        when(facade.startGame(any())).thenThrow(new UnknownMazeException("No maze nowhere"));

        assertErrorDto(mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                .content("{\"playerName\":\"Fares\",\"mazeId\":\"nowhere\",\"levelId\":\"easy\"}")), 404, "/api/games");
    }

    @Test
    void start_missingLevel_400_ErrorDto() throws Exception {
        assertErrorDto(mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                .content("{\"playerName\":\"Fares\",\"mazeId\":\"upper-gallery\"}")), 400, "/api/games");
    }

    @Test
    void move_returns200WithEvents() throws Exception {
        TurnResult turn = new TurnResult(snapshot("g1"), List.of(mock(HeroMoved.class)));
        when(facade.move("g1", Direction.RIGHT)).thenReturn(turn);
        HudSnapshot hud = hudSnapshot();
        when(facade.getHud("g1")).thenReturn(hud);

        mvc.perform(post("/api/games/g1/moves").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"RIGHT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state.gameId").value("g1"))
                .andExpect(jsonPath("$.events[0].type").value("HeroMoved"));
    }

    @Test
    void move_answerCarriesHud_noSecondCallNeeded() throws Exception {
        when(facade.move("g1", Direction.RIGHT)).thenReturn(new TurnResult(snapshot("g1"), List.of()));
        HudSnapshot hud = hudSnapshot();
        when(facade.getHud("g1")).thenReturn(hud);

        mvc.perform(post("/api/games/g1/moves").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"RIGHT\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hud.lives").value(3))
                .andExpect(jsonPath("$.hud.x").value(1))
                .andExpect(jsonPath("$.hud.y").value(1))
                .andExpect(jsonPath("$.hud.turn").value(1))
                .andExpect(jsonPath("$.hud.bearingDegrees").value(90.0))
                .andExpect(jsonPath("$.hud.compass8").value("E"))
                .andExpect(jsonPath("$.hud.gemsCollected").value(0))
                .andExpect(jsonPath("$.hud.levelId").value("easy"));

        verify(facade).getHud("g1");
    }

    @Test
    void illegalMove_400_ErrorDto() throws Exception {
        when(facade.move("g1", Direction.UP)).thenThrow(new IllegalMoveException("Wall at (0,0)"));

        assertErrorDto(mvc.perform(post("/api/games/g1/moves").contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\":\"UP\"}")), 400, "/api/games/g1/moves");
    }

    @Test
    void badBody_400_ErrorDto() throws Exception {
        assertErrorDto(mvc.perform(post("/api/games/g1/moves").contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\":\"UPP\"}")), 400, "/api/games/g1/moves");
    }

    @Test
    void missingDirection_400_ErrorDto() throws Exception {
        assertErrorDto(mvc.perform(post("/api/games/g1/moves").contentType(MediaType.APPLICATION_JSON)
                .content("{}")), 400, "/api/games/g1/moves");
    }

    @Test
    void unknownGame_404_ErrorDto() throws Exception {
        when(facade.getGame("nope")).thenThrow(new GameNotFoundException("No game with id nope"));

        assertErrorDto(mvc.perform(get("/api/games/nope")), 404, "/api/games/nope");
    }

    @Test
    void finishedGame_409_ErrorDto() throws Exception {
        when(facade.move(eq("g1"), any())).thenThrow(new GameFinishedException("Game g1 is over"));

        assertErrorDto(mvc.perform(post("/api/games/g1/moves").contentType(MediaType.APPLICATION_JSON)
                .content("{\"direction\":\"LEFT\"}")), 409, "/api/games/g1/moves");
    }

    @Test
    void errorTimestamp_comesFromClock() throws Exception {
        when(facade.getGame("nope")).thenThrow(new GameNotFoundException("No game with id nope"));

        mvc.perform(get("/api/games/nope"))
                .andExpect(jsonPath("$.timestamp").value(org.hamcrest.Matchers.startsWith("2026-12-13T12:00:00")));
    }

    @Test
    void restart_returns200_sameId() throws Exception {
        when(facade.restart("g1")).thenReturn(snapshot("g1"));

        mvc.perform(post("/api/games/g1/restart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("g1"));
    }

    @Test
    void delete_returns204() throws Exception {
        mvc.perform(delete("/api/games/g1")).andExpect(status().isNoContent());

        verify(facade).deleteGame("g1");
    }

    @Test
    void delete_unknown_404_ErrorDto() throws Exception {
        doThrow(new GameNotFoundException("No game with id nope")).when(facade).deleteGame("nope");

        assertErrorDto(mvc.perform(delete("/api/games/nope")), 404, "/api/games/nope");
    }

    @Test
    void levels_returns200() throws Exception {
        when(facade.listLevels()).thenReturn(List.of(
                new com.alexu.cse223.labyrinth.domain.model.LevelDescriptor("easy", "Easy", 2)));

        mvc.perform(get("/api/levels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("easy"))
                .andExpect(jsonPath("$[0].enemyCount").value(2));
    }

    @Test
    void get_returns200WithState() throws Exception {
        when(facade.getGame("g1")).thenReturn(snapshot("g1"));

        mvc.perform(get("/api/games/g1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value("g1"))
                .andExpect(jsonPath("$.lives").value(3))
                .andExpect(jsonPath("$.score").doesNotExist());
    }

    @Test
    void get_finishedGame_carriesScore() throws Exception {
        GameSnapshot won = new GameSnapshot("g1", "Fares", "easy", GameStatus.WON, 7, 3, 3,
                List.of("###", "S.E", "###"), new Position(2, 1), 2,
                List.of(new Position(1, 1)), List.of(new Position(0, 1)), 1,
                new Score(1, 7, 2, Duration.ofSeconds(42)));
        when(facade.getGame("g1")).thenReturn(won);

        mvc.perform(get("/api/games/g1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WON"))
                .andExpect(jsonPath("$.enemies[0].x").value(1))
                .andExpect(jsonPath("$.gems[0].x").value(0))
                .andExpect(jsonPath("$.score.gemsCollected").value(1))
                .andExpect(jsonPath("$.score.turnsTaken").value(7))
                .andExpect(jsonPath("$.score.livesRemaining").value(2))
                .andExpect(jsonPath("$.score.elapsedSeconds").value(42));
    }

    @Test
    void hud_returns200() throws Exception {
        when(facade.getHud("g1")).thenReturn(new HudSnapshot(2, new Position(4, 5), 9, 45.0, "NE", 1, "hard"));

        mvc.perform(get("/api/games/g1/hud"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lives").value(2))
                .andExpect(jsonPath("$.x").value(4))
                .andExpect(jsonPath("$.y").value(5))
                .andExpect(jsonPath("$.turn").value(9))
                .andExpect(jsonPath("$.bearingDegrees").value(45.0))
                .andExpect(jsonPath("$.compass8").value("NE"))
                .andExpect(jsonPath("$.gemsCollected").value(1))
                .andExpect(jsonPath("$.levelId").value("hard"));
    }

    @Test
    void hud_unknownGame_404_ErrorDto() throws Exception {
        when(facade.getHud("nope")).thenThrow(new GameNotFoundException("No game with id nope"));

        assertErrorDto(mvc.perform(get("/api/games/nope/hud")), 404, "/api/games/nope/hud");
    }

    @Test
    void restart_unknown_404_ErrorDto() throws Exception {
        when(facade.restart("nope")).thenThrow(new GameNotFoundException("No game with id nope"));

        assertErrorDto(mvc.perform(post("/api/games/nope/restart")), 404, "/api/games/nope/restart");
    }

    @Test
    void start_unknownLevel_400_ErrorDto() throws Exception {
        when(facade.startGame(any())).thenThrow(new UnknownLevelException("nightmare"));

        assertErrorDto(mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                .content("{\"mazeId\":\"upper-gallery\",\"levelId\":\"nightmare\"}")), 400, "/api/games");
    }

    @Test
    void start_invalidMaze_400_ErrorDto() throws Exception {
        when(facade.startGame(any())).thenThrow(new InvalidMazeException("exit unreachable"));

        assertErrorDto(mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                .content("{\"mazeId\":\"broken\",\"levelId\":\"easy\"}")), 400, "/api/games");
    }

    @Test
    void start_blankPlayerName_defaultsToPlayer() throws Exception {
        when(facade.startGame(any(StartGameCommand.class))).thenReturn(snapshot("g1"));

        mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"  \",\"mazeId\":\"upper-gallery\",\"levelId\":\"easy\"}"))
                .andExpect(status().isCreated());

        verify(facade).startGame(new StartGameCommand("Player", "upper-gallery", "easy", null));
    }

    @Test
    void start_blankMazeId_400_ErrorDto() throws Exception {
        assertErrorDto(mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)
                .content("{\"mazeId\":\" \",\"levelId\":\"easy\"}")), 400, "/api/games");
    }

    @Test
    void start_emptyBody_400_ErrorDto() throws Exception {
        assertErrorDto(mvc.perform(post("/api/games").contentType(MediaType.APPLICATION_JSON)), 400, "/api/games");
    }

    @Test
    void mazes_returns200() throws Exception {
        when(facade.listMazes()).thenReturn(List.of(new MazeInfo("upper-gallery", "Upper Gallery", 21, 15)));

        mvc.perform(get("/api/mazes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("upper-gallery"))
                .andExpect(jsonPath("$[0].name").value("Upper Gallery"))
                .andExpect(jsonPath("$[0].width").value(21))
                .andExpect(jsonPath("$[0].height").value(15));
    }
}
