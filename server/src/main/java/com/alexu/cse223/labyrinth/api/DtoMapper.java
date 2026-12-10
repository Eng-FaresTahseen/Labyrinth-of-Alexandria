package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.api.dto.EventDto;
import com.alexu.cse223.labyrinth.api.dto.GameStateDto;
import com.alexu.cse223.labyrinth.api.dto.HudDto;
import com.alexu.cse223.labyrinth.api.dto.LevelDto;
import com.alexu.cse223.labyrinth.api.dto.MazeSummaryDto;
import com.alexu.cse223.labyrinth.api.dto.PositionDto;
import com.alexu.cse223.labyrinth.api.dto.ScoreDto;
import com.alexu.cse223.labyrinth.api.dto.StartGameRequest;
import com.alexu.cse223.labyrinth.api.dto.TurnResultDto;
import com.alexu.cse223.labyrinth.domain.adapter.HudSnapshot;
import com.alexu.cse223.labyrinth.domain.engine.TurnResult;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.model.GameSnapshot;
import com.alexu.cse223.labyrinth.domain.model.LevelDescriptor;
import com.alexu.cse223.labyrinth.domain.model.MazeInfo;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.Score;
import com.alexu.cse223.labyrinth.facade.StartGameCommand;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Assembler between the REST contract and the domain: snapshots -> DTOs, request -> command.
 * Domain objects never reach the JSON layer.
 *
 * <p>Owner: Leader (API + Wiring + HUD) · UML: diagram 09</p>
 */
@Component
public class DtoMapper {

    /**
     * Turns the start-game request body into a facade command, applying the default player name.
     *
     * @param request JSON body of POST /api/games
     * @return the facade command
     * @throws IllegalArgumentException if mazeId or levelId is missing (mapped to 400)
     */
    public StartGameCommand toCommand(StartGameRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        requireText(request.mazeId(), "mazeId");
        requireText(request.levelId(), "levelId");
        String player = request.playerName() == null || request.playerName().isBlank()
                ? "Player" : request.playerName().trim();
        return new StartGameCommand(player, request.mazeId(), request.levelId(), request.seed());
    }

    /**
     * Converts a game snapshot into its JSON representation.
     *
     * @param snapshot immutable game snapshot
     * @return the JSON game state; {@code score} is null while the game is in progress
     */
    public GameStateDto toDto(GameSnapshot snapshot) {
        return new GameStateDto(
                snapshot.gameId(),
                snapshot.status().name(),
                snapshot.playerName(),
                snapshot.levelId(),
                snapshot.turn(),
                snapshot.width(),
                snapshot.height(),
                List.copyOf(snapshot.grid()),
                toDto(snapshot.hero()),
                snapshot.lives(),
                snapshot.enemies().stream().map(DtoMapper::toDto).toList(),
                snapshot.gems().stream().map(DtoMapper::toDto).toList(),
                snapshot.gemsCollected(),
                snapshot.score() == null ? null : toDto(snapshot.score()));
    }

    /**
     * Converts one turn (state, events and the HUD after it) into the JSON a client needs per move.
     *
     * @param result snapshot + events of one turn
     * @param hud    the HUD after that turn, so the client needs only one call per move
     * @return the JSON turn result: state, events in publish order, and the HUD
     */
    public TurnResultDto toDto(TurnResult result, HudSnapshot hud) {
        return new TurnResultDto(toDto(result.snapshot()),
                result.events().stream().map(this::toDto).toList(),
                toDto(hud));
    }

    /**
     * Converts a HUD snapshot into its JSON representation.
     *
     * @param hud HUD snapshot
     * @return the JSON HUD
     */
    public HudDto toDto(HudSnapshot hud) {
        return new HudDto(hud.lives(), hud.position().x(), hud.position().y(), hud.turn(),
                hud.bearingDegrees(), hud.compass8(), hud.gemsCollected(), hud.levelId());
    }

    /**
     * Converts a maze summary into its JSON representation.
     *
     * @param info maze summary
     * @return the JSON maze summary
     */
    public MazeSummaryDto toDto(MazeInfo info) {
        return new MazeSummaryDto(info.id(), info.name(), info.width(), info.height());
    }

    /**
     * Converts a level descriptor into its JSON representation.
     *
     * @param level level descriptor
     * @return the JSON level
     */
    public LevelDto toDto(LevelDescriptor level) {
        return new LevelDto(level.id(), level.displayName(), level.enemyCount());
    }

    /**
     * Converts any event generically: {@code type} is the simple class name and {@code payload}
     * holds its own fields (gameId and turn included). A new event type needs no change here.
     *
     * @param event a domain event
     * @return the JSON event
     */
    public EventDto toDto(GameEvent event) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("gameId", event.gameId());
        payload.put("turn", event.turn());
        for (Class<?> type = event.getClass(); type != null && type != GameEvent.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                payload.putIfAbsent(field.getName(), jsonValue(read(field, event)));
            }
        }
        return new EventDto(event.getClass().getSimpleName(), payload);
    }

    private static Object read(Field field, Object target) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private Object jsonValue(Object value) {
        if (value instanceof Position p) {
            return toDto(p);
        }
        if (value instanceof Score s) {
            return toDto(s);
        }
        if (value instanceof Enum<?> e) {
            return e.name();
        }
        if (value instanceof List<?> list) {
            List<Object> out = new ArrayList<>(list.size());
            for (Object item : list) {
                out.add(jsonValue(item));
            }
            return out;
        }
        return value;
    }

    private static PositionDto toDto(Position p) {
        return p == null ? null : new PositionDto(p.x(), p.y());
    }

    private static ScoreDto toDto(Score s) {
        return new ScoreDto(s.gemsCollected(), s.turnsTaken(), s.livesRemaining(), s.elapsed().toSeconds());
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}
